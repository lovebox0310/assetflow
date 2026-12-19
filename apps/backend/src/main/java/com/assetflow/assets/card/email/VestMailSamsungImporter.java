package com.assetflow.assets.card.email;

import com.assetflow.assets.CardImportLedger;
import com.assetflow.assets.CardStatementLedger;
import com.assetflow.assets.card.CardContract;
import com.assetflow.assets.card.CardImportCipher;
import com.assetflow.expenses.categories.CategoryClassifier;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 삼성카드 VestMail 이메일 명세서 수집기 (§68).
 *
 * <p>{@code "이용상세내역서"} 메일의 HTML 첨부를 받아 Playwright 기반 Node 스크립트로
 * 복호화하고, 12컬럼 거래 표를 정규화해 {@link CardImportLedger}에 저장한다.</p>
 *
 * <p>§135: '이용대금 명세서'(청구서)와 '이용상세내역서'(거래내역)가 같은 첨부명을 써서
 * 최신 1건만 받으면 청구서가 영원히 선택됐다. 그래서 최신순 후보 N건을 받아
 * <b>detail(행 있음) 후보를 찾으면 즉시 채택</b>하고, 없을 때만 최신 청구서로
 * 기간·총액을 남긴다.</p>
 *
 * <p>현대카드와 다른 점:</p>
 * <ul>
 *   <li>복호화 폼이 {@code #decForm / #password / #confirm} 이고, 복호화가 끝나면
 *       {@code document.write()} 로 문서 전체가 교체된다.</li>
 *   <li>사업자번호·업종이 표에 같이 들어있어 §67 자동 분류를 즉시 적용할 수 있다.</li>
 *   <li>이용일이 {@code YYYY-MM-DD} 로 완전하므로 연도 추정이 필요 없다.</li>
 * </ul>
 */
@Component
public class VestMailSamsungImporter {

    private static final Logger log = LoggerFactory.getLogger(VestMailSamsungImporter.class);

    /** 제목에 찍히는 날짜·연월·4자리 이상 숫자(승인번호·이용기간 등)는 마스킹한다. */
    private static final String DATE_TOKEN = "\\d{4}[-./]\\d{1,2}[-./]\\d{1,2}";
    private static final String YEAR_MONTH_TOKEN = "\\d{4}[-./]\\d{1,2}";
    private static final String DIGIT_RUN = "\\d{4,}";
    private static final String EMAIL_TOKEN = "[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}";

    private final CardImportCipher cipher;
    private final CardImportLedger ledger;
    private final CardStatementLedger statementLedger;
    private final CardEmailImportSettingsLedger settingsLedger;
    private final ObjectMapper objectMapper;
    private final CardEmailAttachmentDownloader downloader;
    private final CategoryClassifier categoryClassifier;
    private final String scriptDir;
    private final String cardCompanyLabel;
    private final int maxCandidates;

    @Autowired
    public VestMailSamsungImporter(CardImportCipher cipher,
                                   CardImportLedger ledger,
                                   CardStatementLedger statementLedger,
                                   CardEmailImportSettingsLedger settingsLedger,
                                   ObjectMapper objectMapper,
                                   CardEmailAttachmentDownloader downloader,
                                   CategoryClassifier categoryClassifier,
                                   @Value("${app.card.vestmail.samsung.script-dir:}") String scriptDir,
                                   @Value("${app.card.email.max-candidates:5}") int maxCandidates) {
        this.cipher = cipher;
        this.ledger = ledger;
        this.statementLedger = statementLedger;
        this.settingsLedger = settingsLedger;
        this.objectMapper = objectMapper;
        this.downloader = downloader;
        this.categoryClassifier = categoryClassifier;
        this.scriptDir = scriptDir;
        this.cardCompanyLabel = CardContract.loadDefault().companyProfile("samsungcard").cardCompanyLabel();
        this.maxCandidates = maxCandidates <= 0 ? 1 : maxCandidates;
    }

    /** 후보 최대 5건(기존 호출·테스트 호환). */
    public VestMailSamsungImporter(CardImportCipher cipher,
                                   CardImportLedger ledger,
                                   CardStatementLedger statementLedger,
                                   CardEmailImportSettingsLedger settingsLedger,
                                   ObjectMapper objectMapper,
                                   CardEmailAttachmentDownloader downloader,
                                   CategoryClassifier categoryClassifier,
                                   String scriptDir) {
        this(cipher, ledger, statementLedger, settingsLedger, objectMapper, downloader,
                categoryClassifier, scriptDir, 5);
    }

    /** 한 사용자의 삼성카드 이메일 명세서를 수집한다. @return 추출된 거래 행 수 */
    public int importForUser(CardEmailImportSettings settings) {
        if (!settings.enabled()) {
            return 0;
        }

        Path workDir = null;
        try {
            String emailPassword = cipher.decrypt(settings.emailPasswordEnc());
            String vestmailPassword = cipher.decrypt(settings.vestmailPasswordEnc());

            workDir = Files.createTempDirectory("af-vestmail-samsung-");
            List<CardEmailAttachmentDownloader.CandidateAttachment> candidates =
                    downloader.downloadCandidates(
                            settings.emailAddress(), emailPassword, workDir,
                            CardEmailAttachmentDownloader.MailCriteria.samsung(), maxCandidates);
            if (candidates.isEmpty()) {
                log.info("No SamsungCard statement email found for user {}", settings.userId());
                settingsLedger.save(settings.withLastImport("NO_MAIL", Instant.now()));
                return 0;
            }

            return importCandidates(candidates, vestmailPassword, settings);
        } catch (Exception e) {
            log.error("SamsungCard VestMail import failed for user {}", settings.userId(), e);
            settingsLedger.save(settings.withLastImport("FAILED", Instant.now()));
            throw new RuntimeException("SamsungCard VestMail import failed", e);
        } finally {
            if (workDir != null) {
                VestMailScriptSupport.deleteRecursively(workDir, log);
            }
        }
    }

    /**
     * 최신순 후보를 최대 {@link #maxCandidates}건까지 훑어 detail(행 있음) 후보를 채택한다.
     *
     * <p>`kind=detail` 이고 행이 있는 첫 후보에서 즉시 멈춘다 — 더 오래된 후보는
     * Node 를 돌리지 않는다. detail 이 없으면 가장 최신 후보(보통 청구서)로 기간·총액만
     * 반영한다(§72 현행 유지).</p>
     *
     * <p>§135 보완: 청구서(행 없음) 후보는 <b>만나는 자리에서 바로</b> 명세서 요약을
     * 저장한다. 예전에는 detail 을 채택해 return 하면서 그 전에 기억만 해 둔 청구서
     * 요약을 버렸다 — 발송 순서상 청구서가 detail 보다 항상 최신이라 매 실행마다
     * 12월 청구 금액이 통째로 사라졌다(월 카드 금액이 승인일 합계로 폴백).</p>
     */
    private int importCandidates(List<CardEmailAttachmentDownloader.CandidateAttachment> candidates,
                                 String vestmailPassword,
                                 CardEmailImportSettings settings) {
        int limit = Math.min(candidates.size(), maxCandidates);
        CardEmailAttachmentDownloader.CandidateAttachment summaryCandidate = null;
        Extraction summaryExtraction = null;
        boolean statementRecorded = false;
        Exception lastError = null;

        for (int i = 0; i < limit; i++) {
            CardEmailAttachmentDownloader.CandidateAttachment candidate = candidates.get(i);
            Extraction extraction;
            try {
                extraction = extractRows(candidate.file(), vestmailPassword, settings.userId());
            } catch (Exception e) {
                // 후보 1건이 깨져도 다음 후보를 계속 본다 — 청구서 HTML 이 상세내역서
                // 파서와 안 맞는 경우가 실제로 있었다(§135).
                lastError = e;
                log.warn("SamsungCard candidate failed — receivedAt={}, title=\"{}\", rows=0, saved=0, error={}",
                        receivedAtText(candidate), maskTitle(candidate.subject()), e.toString());
                continue;
            }

            if (!extraction.rows().isEmpty() && "detail".equals(extraction.kind())) {
                // 순서: (앞에서 이미 저장된 청구서 요약) → detail 요약 → detail 행 저장 → 로그.
                upsertStatement(extraction);
                int saved = ledger.addAll(extraction.rows());
                log.info("SamsungCard detail adopted — receivedAt={}, title=\"{}\", kind={}, rows={}, saved={}",
                        receivedAtText(candidate), maskTitle(candidate.subject()),
                        extraction.kind(), extraction.rows().size(), saved);
                settingsLedger.save(settings.withLastImport("SUCCESS", Instant.now()));
                return extraction.rows().size();
            }

            // 청구서(행 없음) 후보 — detail 채택으로 return 하더라도 잃지 않도록 지금 저장한다.
            // 후보는 최신순이므로 처음 만난 청구서가 가장 최신이다. 같은 실행에서 두 번째
            // 이후 청구서는 저장하지 않는다(오래된 달이 최신 달을 덮어쓰지 않게).
            if (!statementRecorded && upsertStatement(extraction)) {
                statementRecorded = true;
                log.info("SamsungCard statement recorded — receivedAt={}, title=\"{}\", kind={}, "
                                + "usageMonth={}, amount={}, rows={}, saved=0",
                        receivedAtText(candidate), maskTitle(candidate.subject()), extraction.kind(),
                        usageMonthOf(extraction), extraction.totalAmount(), extraction.rows().size());
            } else {
                log.info("SamsungCard candidate skipped — receivedAt={}, title=\"{}\", kind={}, rows={}, saved=0",
                        receivedAtText(candidate), maskTitle(candidate.subject()),
                        extraction.kind(), extraction.rows().size());
            }
            if (summaryExtraction == null) {
                summaryExtraction = extraction;
                summaryCandidate = candidate;
            }
        }

        if (summaryExtraction != null) {
            int rows = summaryExtraction.rows().isEmpty() ? 0 : summaryExtraction.rows().size();
            if (!statementRecorded) {
                // 여기까지 왔는데 저장된 요약이 없으면(요약이 불완전했던 비정상 후보) 한 번 더 시도한다.
                upsertStatement(summaryExtraction);
            }
            int saved = rows == 0 ? 0 : ledger.addAll(summaryExtraction.rows());
            log.info("SamsungCard {} — receivedAt={}, title=\"{}\", kind={}, statement {} KRW recorded, "
                            + "rows={}, saved={}",
                    rows == 0 ? "billing-only" : "summary-only",
                    receivedAtText(summaryCandidate), maskTitle(summaryCandidate.subject()),
                    summaryExtraction.kind(), summaryExtraction.totalAmount(), rows, saved);
            settingsLedger.save(settings.withLastImport("SUCCESS", Instant.now()));
            return rows;
        }

        if (lastError != null) {
            throw new RuntimeException("SamsungCard VestMail import failed", lastError);
        }
        throw new IllegalStateException("삼성카드 이메일 첨부 후보를 추출하지 못했습니다.");
    }

    /** §72 기간·총액이 온전할 때만 명세서 요약을 저장한다. @return 실제로 저장했으면 true */
    private boolean upsertStatement(Extraction extraction) {
        String usageMonth = usageMonthOf(extraction);
        if (extraction.totalAmount() > 0 && !usageMonth.isBlank()) {
            statementLedger.upsert(new CardStatementLedger.StatementRow(
                    0, cardCompanyLabel, extraction.kind(), usageMonth,
                    extraction.periodStart(), extraction.periodEnd(), extraction.totalAmount(),
                    extraction.rows().size()));
            return true;
        }
        return false;
    }

    /** 이용기간 시작일의 YYYY-MM. 기간을 못 읽었으면 빈 문자열. */
    private static String usageMonthOf(Extraction extraction) {
        String start = extraction.periodStart();
        if (start == null || start.isBlank() || start.length() < 7
                || extraction.periodEnd() == null || extraction.periodEnd().isBlank()) {
            return "";
        }
        return start.substring(0, 7);
    }

    private static String receivedAtText(CardEmailAttachmentDownloader.CandidateAttachment candidate) {
        return candidate.receivedAt() == null ? "-" : candidate.receivedAt().toString();
    }

    /**
     * 로그용 제목 마스킹 — 이메일 주소, 날짜(YYYY-MM-DD), 연월(YYYY-MM), 4자리 이상
     * 연속 숫자를 가린다. 비밀번호·토큰·주소 원문은 로그에 남기지 않는다.
     */
    static String maskTitle(String subject) {
        if (subject == null || subject.isBlank()) {
            return "(no subject)";
        }
        return subject.replaceAll(EMAIL_TOKEN, "***@***")
                .replaceAll(DATE_TOKEN, "****-**-**")
                .replaceAll(YEAR_MONTH_TOKEN, "****-**")
                .replaceAll(DIGIT_RUN, "****");
    }

    /** §72 거래 행과 명세서 요약. 정기 청구서는 rows 가 비고 summary 만 있다. */
    record Extraction(List<CardImportLedger.ImportedRow> rows, String kind,
                      String periodStart, String periodEnd, long totalAmount) {}

    /**
     * Node 스크립트를 실행해 VestMail HTML에서 거래 내역·명세서 요약을 추출한다.
     * 테스트에서 override 할 수 있도록 protected 로 열어둔다.
     */
    protected Extraction extractRows(Path htmlFile,
                                     String vestmailPassword,
                                     Long userId) throws Exception {
        String output;
        try (VestMailScriptSupport.Prepared prepared = VestMailScriptSupport.prepare(
                scriptDir, "extract-samsung-vestmail.mjs", "scripts/card/vestmail-samsung",
                new String[]{"extract-samsung-vestmail.mjs", "samsung-table.mjs",
                        "package.json", "package-lock.json"}, log)) {
            Path script = prepared.dir().resolve("extract-samsung-vestmail.mjs");
            // 비밀번호를 커맨드라인 인자로 넘기면 ps 에 평문이 남는다 — 환경변수로만 전달한다.
            ProcessBuilder pb = new ProcessBuilder(
                    "node", script.toString(), htmlFile.toString(),
                    "--contract=" + prepared.contract());
            pb.environment().put("SAMSUNG_VESTMAIL_PASSWORD", vestmailPassword);
            pb.directory(prepared.dir().toFile());
            pb.redirectErrorStream(true);

            Process process = pb.start();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                output = reader.lines().collect(Collectors.joining("\n"));
            }
            int exitCode = process.waitFor();
            if (exitCode != 0) {
                throw new IllegalStateException("Samsung VestMail extract script failed with exit code "
                        + exitCode + ": " + output);
            }
        }

        JsonNode root = objectMapper.readTree(output);
        return parseExtraction(root);
    }

    /** Node 출력 JSON → 거래 행 + 명세서 요약. 테스트에서 직접 호출할 수 있도록 package-private. */
    Extraction parseExtraction(JsonNode root) {
        List<CardImportLedger.ImportedRow> rows = parseRows(root);
        JsonNode summary = root.path("summary");
        String periodStart = summary.path("periodStart").asText("");
        String periodEnd = summary.path("periodEnd").asText("");
        long totalAmount = summary.path("totalAmount").asLong(0);

        if (!rows.isEmpty()) {
            if (periodStart.isBlank()) {
                periodStart = rows.stream().map(CardImportLedger.ImportedRow::approvedAt)
                        .min(String::compareTo).orElse("");
            }
            if (periodEnd.isBlank()) {
                periodEnd = rows.stream().map(CardImportLedger.ImportedRow::approvedAt)
                        .max(String::compareTo).orElse("");
            }
            if (totalAmount <= 0) {
                totalAmount = rows.stream().mapToLong(CardImportLedger.ImportedRow::grossAmount).sum();
            }
        }
        if (rows.isEmpty() && (periodStart.isBlank() || periodEnd.isBlank() || totalAmount <= 0)) {
            throw new IllegalStateException("삼성카드 명세서의 이용기간·총액을 읽지 못했습니다.");
        }
        String kind = root.path("kind").asText(rows.isEmpty() ? "billing" : "detail");
        return new Extraction(rows, kind, periodStart, periodEnd, totalAmount);
    }

    /** Node 출력 JSON → 원장 행. 테스트에서 직접 호출할 수 있도록 package-private. */
    List<CardImportLedger.ImportedRow> parseRows(JsonNode root) {
        List<CardImportLedger.ImportedRow> rows = new ArrayList<>();
        for (JsonNode node : root.path("rows")) {
            String approvedAt = node.path("approvedAt").asText();
            String merchant = node.path("merchantName").asText();
            long grossAmount = node.path("grossAmount").asLong();
            long vat = node.path("vat").asLong();
            long supplyExVat = node.path("supplyExVat").asLong();
            String cardMasked = node.path("cardMasked").asText("");
            String approvalNo = node.path("approvalNo").asText("");
            String businessNo = node.path("businessNo").asText("");
            String businessCategory = node.path("businessCategory").asText("");
            String memberRelation = node.path("memberRelation").asText("본인");

            // CSV 수동 업로드(parse-samsung.mjs)와 같은 키를 써야 같은 거래가
            // 이메일 수집과 업로드 사이에서 중복 저장되지 않는다(§29.6).
            String rowKey = String.join("|", approvedAt, merchant,
                    String.valueOf(grossAmount), String.valueOf(vat), approvalNo, cardMasked);

            // §67: 이 명세서에는 사업자번호·업종이 들어있으므로 저장 시점에 분류한다.
            CategoryClassifier.Classification classified = categoryClassifier.classify(
                    merchant, businessCategory, businessNo);
            String expenseKind = classified == null || classified.unclassified()
                    ? null : classified.category();
            String subCategory = classified == null ? null : classified.subCategory();

            rows.add(new CardImportLedger.ImportedRow(
                    rowKey,
                    approvedAt,
                    merchant,
                    supplyExVat,
                    vat,
                    grossAmount,
                    cardMasked,
                    expenseKind,
                    subCategory,
                    businessNo,
                    businessCategory,
                    memberRelation.isBlank() ? "본인" : memberRelation,
                    cardCompanyLabel,
                    CardImportLedger.SOURCE_EMAIL));
        }
        return rows;
    }
}
