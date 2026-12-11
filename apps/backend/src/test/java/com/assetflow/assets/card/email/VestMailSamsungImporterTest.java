package com.assetflow.assets.card.email;

import com.assetflow.assets.CardImportLedger;
import com.assetflow.assets.CardStatementLedger;
import com.assetflow.assets.InMemoryCardStatementLedger;
import com.assetflow.assets.card.CardImportCipher;
import com.assetflow.expenses.categories.InMemoryCategoryClassifier;
import com.fasterxml.jackson.databind.ObjectMapper;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.LoggerFactory;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 삼성카드 VestMail 수집기 통합 흐름 테스트 (§68).
 *
 * <p>실제 IMAP/Playwright는 mock/substitution으로 대체하고, 설정 복호화 → 첨부 다운로드
 * → 거래 행 추출 → 원장 저장 → 상태 갱신 흐름을 검증한다.</p>
 */
@ExtendWith(MockitoExtension.class)
class VestMailSamsungImporterTest {

    @Mock
    private CardImportLedger ledger;

    @Mock
    private CardStatementLedger statementLedger;

    @Mock
    private CardEmailImportSettingsLedger settingsLedger;

    private final CardImportCipher cipher = new CardImportCipher("test-key", null);
    private final ObjectMapper objectMapper = new ObjectMapper();

    private CardEmailImportSettings settings(boolean enabled) {
        return new CardEmailImportSettings(
                1L, 1L, enabled, "samsungcard", "gmail", "a@b.com",
                cipher.encrypt("app-pass"), cipher.encrypt("vest-pass"), null, null);
    }

    @Test
    void disabledSettingDoesNothing() {
        CardEmailAttachmentDownloader downloader = (email, password, workDir, criteria) -> {
            throw new AssertionError("should not be called");
        };
        VestMailSamsungImporter importer = new VestMailSamsungImporter(
                cipher, ledger, statementLedger, settingsLedger, objectMapper, downloader,
                new InMemoryCategoryClassifier(), "");

        assertThat(importer.importForUser(settings(false))).isZero();
        verify(ledger, never()).addAll(any());
        verify(settingsLedger, never()).save(any());
    }

    @Test
    void importsRowsAndSavesSuccessStatus() throws Exception {
        Path fakeHtml = Files.createTempFile("samsung", ".html");
        fakeHtml.toFile().deleteOnExit();
        CardEmailAttachmentDownloader downloader = (email, password, workDir, criteria) -> {
            // §68: 삼성카드 메일만 골라야 한다 — 이용대금 명세서가 섞이면 안 된다.
            assertThat(criteria.subjectKeyword()).isEqualTo("삼성카드");
            assertThat(criteria.attachmentContains()).isEqualTo("samsungcard_detail");
            return fakeHtml;
        };

        CardImportLedger.ImportedRow row = new CardImportLedger.ImportedRow(
                "2026-10-06|마망 젤라또|25500|2316|92808086|9420-83**-****-6026",
                "2026-10-06", "마망 젤라또", 23184, 2316, 25500,
                "9420-83**-****-6026", "식비", "카페/간식",
                "2760202986", "제과점,아이스크림점", "본인", "삼성카드");

        VestMailSamsungImporter importer = new VestMailSamsungImporter(
                cipher, ledger, statementLedger, settingsLedger, objectMapper, downloader,
                new InMemoryCategoryClassifier(), "") {
            @Override
            protected Extraction extractRows(Path htmlFile,
                                             String vestmailPassword,
                                             Long userId) {
                assertThat(htmlFile).isEqualTo(fakeHtml);
                return new Extraction(List.of(row), "detail", "2026-10-06", "2026-10-06", 25500);
            }
        };

        assertThat(importer.importForUser(settings(true))).isEqualTo(1);

        ArgumentCaptor<List<CardImportLedger.ImportedRow>> rowsCaptor = ArgumentCaptor.captor();
        verify(ledger, times(1)).addAll(rowsCaptor.capture());
        assertThat(rowsCaptor.getValue()).containsExactly(row);

        // §72 명세서 기간·총액도 저장한다.
        ArgumentCaptor<CardStatementLedger.StatementRow> statementCaptor =
                ArgumentCaptor.forClass(CardStatementLedger.StatementRow.class);
        verify(statementLedger, times(1)).upsert(statementCaptor.capture());
        assertThat(statementCaptor.getValue().usageMonth()).isEqualTo("2026-10");
        assertThat(statementCaptor.getValue().totalAmount()).isEqualTo(25500);
        assertThat(statementCaptor.getValue().kind()).isEqualTo("detail");

        ArgumentCaptor<CardEmailImportSettings> settingsCaptor =
                ArgumentCaptor.forClass(CardEmailImportSettings.class);
        verify(settingsLedger, times(1)).save(settingsCaptor.capture());
        assertThat(settingsCaptor.getValue().lastImportStatus()).isEqualTo("SUCCESS");
        assertThat(settingsCaptor.getValue().lastImportAt()).isNotNull();
    }

    @Test
    void noAttachmentSavesNoMailStatus() {
        CardEmailAttachmentDownloader downloader = (email, password, workDir, criteria) -> null;
        VestMailSamsungImporter importer = new VestMailSamsungImporter(
                cipher, ledger, statementLedger, settingsLedger, objectMapper, downloader,
                new InMemoryCategoryClassifier(), "");

        assertThat(importer.importForUser(settings(true))).isZero();
        verify(ledger, never()).addAll(any());

        ArgumentCaptor<CardEmailImportSettings> settingsCaptor =
                ArgumentCaptor.forClass(CardEmailImportSettings.class);
        verify(settingsLedger, times(1)).save(settingsCaptor.capture());
        assertThat(settingsCaptor.getValue().lastImportStatus()).isEqualTo("NO_MAIL");
    }

    @Test
    void decryptionFailureIsRecordedAsFailedStatus() {
        Path fakeHtml = Path.of("/tmp/does-not-matter.html");
        CardEmailAttachmentDownloader downloader = (email, password, workDir, criteria) -> fakeHtml;
        VestMailSamsungImporter importer = new VestMailSamsungImporter(
                cipher, ledger, statementLedger, settingsLedger, objectMapper, downloader,
                new InMemoryCategoryClassifier(), "") {
            @Override
            protected Extraction extractRows(Path htmlFile,
                                             String vestmailPassword,
                                             Long userId) throws Exception {
                throw new IllegalStateException("VestMail 복호화 실패: 비밀번호 입력이 잘못되었습니다.");
            }
        };

        org.junit.jupiter.api.Assertions.assertThrows(RuntimeException.class,
                () -> importer.importForUser(settings(true)));

        ArgumentCaptor<CardEmailImportSettings> settingsCaptor =
                ArgumentCaptor.forClass(CardEmailImportSettings.class);
        verify(settingsLedger, times(1)).save(settingsCaptor.capture());
        assertThat(settingsCaptor.getValue().lastImportStatus()).isEqualTo("FAILED");
        verify(ledger, never()).addAll(any());
    }

    @Test
    void nodeOutputIsMappedWithBusinessNumberAndClassification() throws Exception {
        // 실제 추출기 출력 형태를 그대로 넣어 §67 분류·사업자번호 매핑과
        // CSV 업로드와 동일한 rowKey 생성까지 확인한다.
        String json = """
                {"source":"samsungcard-email","count":1,"rows":[{
                  "approvedAt":"2026-10-06","merchantName":"다솜이비인후과",
                  "grossAmount":25500,"vat":2316,"supplyExVat":23184,
                  "cardMasked":"9420-83**-****-6026","approvalNo":"92808086",
                  "businessNo":"1359128490","businessCategory":"병원","memberRelation":"본인"}]}
                """;
        VestMailSamsungImporter importer = new VestMailSamsungImporter(
                cipher, ledger, statementLedger, settingsLedger, objectMapper,
                (email, password, workDir, criteria) -> null, new InMemoryCategoryClassifier(), "");

        List<CardImportLedger.ImportedRow> rows =
                importer.parseRows(objectMapper.readTree(json));

        assertThat(rows).hasSize(1);
        CardImportLedger.ImportedRow row = rows.get(0);
        assertThat(row.rowKey()).isEqualTo(
                "2026-10-06|다솜이비인후과|25500|2316|92808086|9420-83**-****-6026");
        assertThat(row.businessNo()).isEqualTo("1359128490");
        assertThat(row.businessCategory()).isEqualTo("병원");
        assertThat(row.cardCompany()).isEqualTo("삼성카드");
        assertThat(row.memberRelation()).isEqualTo("본인");
        // §67: 시드에 있는 사업자번호라 키워드("병원")보다 먼저 매칭돼 병원비가 된다.
        assertThat(row.expenseKind()).isEqualTo("건강/의료");
        assertThat(row.subCategory()).isEqualTo("병원비");
    }

    @Test
    void billingStatementSummaryWithoutRowsIsParsed() throws Exception {
        // §72 정기 청구서는 거래 표가 없고 요약만 있다. 기간·총액을 읽어야 한다.
        String json = """
                {"source":"samsungcard-email","kind":"billing","count":0,
                 "summary":{"periodStart":"2026-09-03","periodEnd":"2026-10-02","totalAmount":890156},
                 "rows":[]}
                """;
        VestMailSamsungImporter importer = new VestMailSamsungImporter(
                cipher, ledger, statementLedger, settingsLedger, objectMapper,
                (email, password, workDir, criteria) -> null, new InMemoryCategoryClassifier(), "");

        VestMailSamsungImporter.Extraction extraction =
                importer.parseExtraction(objectMapper.readTree(json));

        assertThat(extraction.rows()).isEmpty();
        assertThat(extraction.kind()).isEqualTo("billing");
        assertThat(extraction.periodStart()).isEqualTo("2026-09-03");
        assertThat(extraction.periodEnd()).isEqualTo("2026-10-02");
        assertThat(extraction.totalAmount()).isEqualTo(890156);
    }

    // ------------------------------------------------------------------
    // §73 후보 선택 — 최신 청구서가 있어도 더 오래된 상세내역서를 채택해야 한다.
    // ------------------------------------------------------------------

    private static CardImportLedger.ImportedRow detailRow(String key, String approvedAt, long amount) {
        return new CardImportLedger.ImportedRow(
                key, approvedAt, "마망 젤라또", amount - 231, 231, amount,
                "9420-83**-****-6026", "식비", "카페/간식",
                "2760202986", "제과점,아이스크림점", "본인", "삼성카드");
    }

    /** 후보 목록을 그대로 돌려주는 가짜 다운로더. download() 는 호출되면 실패한다. */
    private static CardEmailAttachmentDownloader candidateDownloader(
            List<CardEmailAttachmentDownloader.CandidateAttachment> candidates) {
        return new CardEmailAttachmentDownloader() {
            @Override
            public Path download(String email, String password, Path workDir,
                                 CardEmailAttachmentDownloader.MailCriteria criteria) {
                throw new AssertionError("download() 대신 downloadCandidates() 를 써야 한다");
            }

            @Override
            public List<CardEmailAttachmentDownloader.CandidateAttachment> downloadCandidates(
                    String email, String password, Path workDir,
                    CardEmailAttachmentDownloader.MailCriteria criteria, int maxCandidates) {
                return candidates;
            }
        };
    }

    private static CardEmailAttachmentDownloader.CandidateAttachment candidate(
            Path file, String subject, Instant receivedAt) {
        return new CardEmailAttachmentDownloader.CandidateAttachment(file, subject, receivedAt);
    }

    @Test
    void olderDetailIsAdoptedEvenWhenNewestCandidateIsBilling() throws Exception {
        Path billingHtml = Files.createTempFile("samsung-billing", ".html");
        Path detailHtml = Files.createTempFile("samsung-detail", ".html");
        Path oldestHtml = Files.createTempFile("samsung-oldest", ".html");
        billingHtml.toFile().deleteOnExit();
        detailHtml.toFile().deleteOnExit();
        oldestHtml.toFile().deleteOnExit();

        // 최신순: 청구서(11-05) → 상세내역서(10-07) → 더 오래된 청구서(09-05)
        CardEmailAttachmentDownloader downloader = candidateDownloader(List.of(
                candidate(billingHtml, "삼성카드 2026-10-05 이용대금 명세서 632609",
                        Instant.parse("2026-11-05T00:03:00Z")),
                candidate(detailHtml, "삼성카드 이용상세내역서 2026-10-06",
                        Instant.parse("2026-10-07T00:03:00Z")),
                candidate(oldestHtml, "삼성카드 2026-09-05 이용대금 명세서",
                        Instant.parse("2026-10-05T00:03:00Z"))));

        CardImportLedger.ImportedRow row = detailRow("detail-row-1", "2026-10-06", 25500);
        AtomicInteger extractCalls = new AtomicInteger();

        VestMailSamsungImporter importer = new VestMailSamsungImporter(
                cipher, ledger, statementLedger, settingsLedger, objectMapper, downloader,
                new InMemoryCategoryClassifier(), "", 5) {
            @Override
            protected Extraction extractRows(Path htmlFile, String vestmailPassword, Long userId) {
                extractCalls.incrementAndGet();
                if (htmlFile.equals(billingHtml)) {
                    return new Extraction(List.of(), "billing", "2026-09-03", "2026-10-02", 632609);
                }
                return new Extraction(List.of(row), "detail", "2026-10-06", "2026-10-06", 25500);
            }
        };
        when(ledger.addAll(any())).thenReturn(1);

        assertThat(importer.importForUser(settings(true))).isEqualTo(1);

        // 청구서 1회 + 상세내역서 1회 = 2회. 세 번째 후보는 추출하지 않는다.
        assertThat(extractCalls.get()).isEqualTo(2);

        ArgumentCaptor<List<CardImportLedger.ImportedRow>> rowsCaptor = ArgumentCaptor.captor();
        verify(ledger, times(1)).addAll(rowsCaptor.capture());
        assertThat(rowsCaptor.getValue()).containsExactly(row);

        // §135 보완: 청구서 요약이 먼저, 채택된 상세내역서 요약이 다음에 저장된다.
        ArgumentCaptor<CardStatementLedger.StatementRow> statementCaptor =
                ArgumentCaptor.forClass(CardStatementLedger.StatementRow.class);
        verify(statementLedger, times(2)).upsert(statementCaptor.capture());
        List<CardStatementLedger.StatementRow> statements = statementCaptor.getAllValues();
        assertThat(statements).extracting(CardStatementLedger.StatementRow::kind)
                .containsExactly("billing", "detail");
        assertThat(statements.get(0).totalAmount()).isEqualTo(632609);
        assertThat(statements.get(0).usageMonth()).isEqualTo("2026-09");
        assertThat(statements.get(1).totalAmount()).isEqualTo(25500);
        assertThat(statements.get(1).usageMonth()).isEqualTo("2026-10");

        ArgumentCaptor<CardEmailImportSettings> settingsCaptor =
                ArgumentCaptor.forClass(CardEmailImportSettings.class);
        verify(settingsLedger, times(1)).save(settingsCaptor.capture());
        assertThat(settingsCaptor.getValue().lastImportStatus()).isEqualTo("SUCCESS");
    }

    @Test
    void billingThenDetailKeepsBillingStatement() throws Exception {
        // 실제 발송 순서: 청구서(1/11 도착)가 상세내역서(12/16 도착)보다 최신이다.
        Path billingHtml = Files.createTempFile("samsung-bill-12", ".html");
        Path detailHtml = Files.createTempFile("samsung-detail-12", ".html");
        billingHtml.toFile().deleteOnExit();
        detailHtml.toFile().deleteOnExit();

        CardEmailAttachmentDownloader downloader = candidateDownloader(List.of(
                candidate(billingHtml, "삼성카드 2027-01-05 이용대금 명세서",
                        Instant.parse("2027-01-11T00:03:00Z")),
                candidate(detailHtml, "삼성카드 이용상세내역서 2026-12-16",
                        Instant.parse("2026-12-16T00:03:00Z"))));

        List<CardImportLedger.ImportedRow> rows = List.of(
                detailRow("d1", "2026-12-05", 10000),
                detailRow("d2", "2026-12-10", 20000),
                detailRow("d3", "2026-12-15", 30000));

        VestMailSamsungImporter importer = new VestMailSamsungImporter(
                cipher, ledger, statementLedger, settingsLedger, objectMapper, downloader,
                new InMemoryCategoryClassifier(), "", 5) {
            @Override
            protected Extraction extractRows(Path htmlFile, String vestmailPassword, Long userId) {
                if (htmlFile.equals(billingHtml)) {
                    return new Extraction(List.of(), "billing", "2026-12-03", "2027-01-02", 500000);
                }
                return new Extraction(rows, "detail", "2026-12-03", "2027-01-02", 480000);
            }
        };
        when(ledger.addAll(any())).thenReturn(3);

        assertThat(importer.importForUser(settings(true))).isEqualTo(3);

        // ① 청구서 금액이 남는다 ② detail 요약도 남는다.
        ArgumentCaptor<CardStatementLedger.StatementRow> statementCaptor =
                ArgumentCaptor.forClass(CardStatementLedger.StatementRow.class);
        verify(statementLedger, times(2)).upsert(statementCaptor.capture());
        List<CardStatementLedger.StatementRow> statements = statementCaptor.getAllValues();
        assertThat(statements).extracting(CardStatementLedger.StatementRow::kind)
                .containsExactly("billing", "detail");
        assertThat(statements).extracting(CardStatementLedger.StatementRow::usageMonth)
                .containsExactly("2026-12", "2026-12");
        assertThat(statements.get(0).totalAmount()).isEqualTo(500000);

        // ③ detail 행이 저장된다.
        ArgumentCaptor<List<CardImportLedger.ImportedRow>> rowsCaptor = ArgumentCaptor.captor();
        verify(ledger, times(1)).addAll(rowsCaptor.capture());
        assertThat(rowsCaptor.getValue()).containsExactlyElementsOf(rows);

        // ④ SUCCESS 유지.
        ArgumentCaptor<CardEmailImportSettings> settingsCaptor =
                ArgumentCaptor.forClass(CardEmailImportSettings.class);
        verify(settingsLedger, times(1)).save(settingsCaptor.capture());
        assertThat(settingsCaptor.getValue().lastImportStatus()).isEqualTo("SUCCESS");
    }

    @Test
    void detailFirstCandidateUpsertsOnlyDetail() throws Exception {
        // detail 이 첫 후보면 종전대로 청구서 없이 detail 만 저장한다(불필요한 추출도 없다).
        Path detailHtml = Files.createTempFile("samsung-detail-first", ".html");
        Path billingHtml = Files.createTempFile("samsung-bill-second", ".html");
        detailHtml.toFile().deleteOnExit();
        billingHtml.toFile().deleteOnExit();

        CardEmailAttachmentDownloader downloader = candidateDownloader(List.of(
                candidate(detailHtml, "삼성카드 이용상세내역서 2026-12-16",
                        Instant.parse("2026-12-16T00:03:00Z")),
                candidate(billingHtml, "삼성카드 이용대금 명세서",
                        Instant.parse("2026-11-11T00:03:00Z"))));

        List<CardImportLedger.ImportedRow> rows = List.of(
                detailRow("d1", "2026-12-05", 10000),
                detailRow("d2", "2026-12-10", 20000));
        AtomicInteger extractCalls = new AtomicInteger();

        VestMailSamsungImporter importer = new VestMailSamsungImporter(
                cipher, ledger, statementLedger, settingsLedger, objectMapper, downloader,
                new InMemoryCategoryClassifier(), "", 5) {
            @Override
            protected Extraction extractRows(Path htmlFile, String vestmailPassword, Long userId) {
                extractCalls.incrementAndGet();
                return new Extraction(rows, "detail", "2026-12-03", "2027-01-02", 30000);
            }
        };
        when(ledger.addAll(any())).thenReturn(2);

        assertThat(importer.importForUser(settings(true))).isEqualTo(2);

        assertThat(extractCalls.get()).isEqualTo(1);
        verify(ledger, times(1)).addAll(any());

        ArgumentCaptor<CardStatementLedger.StatementRow> statementCaptor =
                ArgumentCaptor.forClass(CardStatementLedger.StatementRow.class);
        verify(statementLedger, times(1)).upsert(statementCaptor.capture());
        assertThat(statementCaptor.getValue().kind()).isEqualTo("detail");
        assertThat(statementCaptor.getValue().totalAmount()).isEqualTo(30000);

        ArgumentCaptor<CardEmailImportSettings> settingsCaptor =
                ArgumentCaptor.forClass(CardEmailImportSettings.class);
        verify(settingsLedger, times(1)).save(settingsCaptor.capture());
        assertThat(settingsCaptor.getValue().lastImportStatus()).isEqualTo("SUCCESS");
    }

    @Test
    void billingSurvivesDetailThroughImportInRealLedger() throws Exception {
        // M1: mock 대신 실제 InMemoryCardStatementLedger 로 지속 결과를 확인한다.
        // 청구서(500000) → detail(480000) 이 같은 기간이면 detail 이 청구서 행을 덮어쓰면 안 된다.
        InMemoryCardStatementLedger statements = new InMemoryCardStatementLedger();

        Path billingHtml = Files.createTempFile("samsung-bill-same", ".html");
        Path detailHtml = Files.createTempFile("samsung-detail-same", ".html");
        billingHtml.toFile().deleteOnExit();
        detailHtml.toFile().deleteOnExit();

        CardEmailAttachmentDownloader downloader = candidateDownloader(List.of(
                candidate(billingHtml, "삼성카드 2027-01-05 이용대금 명세서",
                        Instant.parse("2027-01-11T00:03:00Z")),
                candidate(detailHtml, "삼성카드 이용상세내역서 2026-12-16",
                        Instant.parse("2026-12-16T00:03:00Z"))));

        List<CardImportLedger.ImportedRow> rows = List.of(
                detailRow("d1", "2026-12-05", 10000),
                detailRow("d2", "2026-12-10", 20000),
                detailRow("d3", "2026-12-15", 30000));

        VestMailSamsungImporter importer = new VestMailSamsungImporter(
                cipher, ledger, statements, settingsLedger, objectMapper, downloader,
                new InMemoryCategoryClassifier(), "", 5) {
            @Override
            protected Extraction extractRows(Path htmlFile, String vestmailPassword, Long userId) {
                if (htmlFile.equals(billingHtml)) {
                    return new Extraction(List.of(), "billing", "2026-12-03", "2027-01-02", 500000);
                }
                return new Extraction(rows, "detail", "2026-12-03", "2027-01-02", 480000);
            }
        };
        when(ledger.addAll(any())).thenReturn(3);

        assertThat(importer.importForUser(settings(true))).isEqualTo(3);

        List<CardStatementLedger.StatementRow> stored = statements.inRange("2026-12", "2026-12");
        assertThat(stored).hasSize(1);
        assertThat(stored.get(0).kind()).isEqualTo("billing");
        assertThat(stored.get(0).totalAmount()).isEqualTo(500000);
        assertThat(stored.get(0).cardCompany()).isEqualTo("삼성카드");
    }

    @Test
    void newestBillingIsUsedWhenNoDetailCandidateExists() throws Exception {
        Path newestBilling = Files.createTempFile("samsung-bill-new", ".html");
        Path olderBilling = Files.createTempFile("samsung-bill-old", ".html");
        newestBilling.toFile().deleteOnExit();
        olderBilling.toFile().deleteOnExit();

        CardEmailAttachmentDownloader downloader = candidateDownloader(List.of(
                candidate(newestBilling, "삼성카드 2026-10-05 이용대금 명세서",
                        Instant.parse("2026-11-05T00:03:00Z")),
                candidate(olderBilling, "삼성카드 2026-09-05 이용대금 명세서",
                        Instant.parse("2026-10-05T00:03:00Z"))));

        VestMailSamsungImporter importer = new VestMailSamsungImporter(
                cipher, ledger, statementLedger, settingsLedger, objectMapper, downloader,
                new InMemoryCategoryClassifier(), "", 5) {
            @Override
            protected Extraction extractRows(Path htmlFile, String vestmailPassword, Long userId) {
                if (htmlFile.equals(newestBilling)) {
                    return new Extraction(List.of(), "billing", "2026-09-03", "2026-10-02", 632609);
                }
                return new Extraction(List.of(), "billing", "2026-08-03", "2026-09-02", 111111);
            }
        };

        assertThat(importer.importForUser(settings(true))).isZero();
        verify(ledger, never()).addAll(any());

        ArgumentCaptor<CardStatementLedger.StatementRow> statementCaptor =
                ArgumentCaptor.forClass(CardStatementLedger.StatementRow.class);
        verify(statementLedger, times(1)).upsert(statementCaptor.capture());
        assertThat(statementCaptor.getValue().kind()).isEqualTo("billing");
        assertThat(statementCaptor.getValue().totalAmount()).isEqualTo(632609);
        assertThat(statementCaptor.getValue().usageMonth()).isEqualTo("2026-09");

        ArgumentCaptor<CardEmailImportSettings> settingsCaptor =
                ArgumentCaptor.forClass(CardEmailImportSettings.class);
        verify(settingsLedger, times(1)).save(settingsCaptor.capture());
        assertThat(settingsCaptor.getValue().lastImportStatus()).isEqualTo("SUCCESS");
    }

    @Test
    void candidateScanStopsAtMaxCandidates() throws Exception {
        List<CardEmailAttachmentDownloader.CandidateAttachment> ten = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            Path html = Files.createTempFile("samsung-bill-" + i, ".html");
            html.toFile().deleteOnExit();
            ten.add(candidate(html, "삼성카드 이용대금 명세서 " + i,
                    Instant.parse("2026-11-05T00:00:00Z").minusSeconds(i * 86400L)));
        }

        AtomicInteger extractCalls = new AtomicInteger();
        VestMailSamsungImporter importer = new VestMailSamsungImporter(
                cipher, ledger, statementLedger, settingsLedger, objectMapper,
                candidateDownloader(ten), new InMemoryCategoryClassifier(), "", 2) {
            @Override
            protected Extraction extractRows(Path htmlFile, String vestmailPassword, Long userId) {
                extractCalls.incrementAndGet();
                return new Extraction(List.of(), "billing", "2026-09-03", "2026-10-02", 632609);
            }
        };

        assertThat(importer.importForUser(settings(true))).isZero();
        assertThat(extractCalls.get()).isEqualTo(2);
        verify(ledger, never()).addAll(any());
    }

    @Test
    void candidateLogsCarryKindReceivedAtMaskedTitleAndCounts() throws Exception {
        Path detailHtml = Files.createTempFile("samsung-detail-log", ".html");
        detailHtml.toFile().deleteOnExit();
        Path billingHtml = Files.createTempFile("samsung-billing-log", ".html");
        billingHtml.toFile().deleteOnExit();

        CardEmailAttachmentDownloader downloader = candidateDownloader(List.of(
                candidate(billingHtml, "삼성카드 2026-10-05 이용대금 명세서 a@b.com",
                        Instant.parse("2026-11-05T00:03:00Z")),
                candidate(detailHtml, "삼성카드 이용상세내역서 2026-10-06",
                        Instant.parse("2026-10-07T00:03:00Z"))));

        List<CardImportLedger.ImportedRow> detailRows = List.of(
                detailRow("r1", "2026-10-06", 1000),
                detailRow("r2", "2026-10-06", 2000),
                detailRow("r3", "2026-10-06", 3000));

        VestMailSamsungImporter importer = new VestMailSamsungImporter(
                cipher, ledger, statementLedger, settingsLedger, objectMapper, downloader,
                new InMemoryCategoryClassifier(), "", 5) {
            @Override
            protected Extraction extractRows(Path htmlFile, String vestmailPassword, Long userId) {
                if (htmlFile.equals(billingHtml)) {
                    return new Extraction(List.of(), "billing", "2026-09-03", "2026-10-02", 632609);
                }
                return new Extraction(detailRows, "detail", "2026-10-06", "2026-10-06", 6000);
            }
        };
        when(ledger.addAll(any())).thenReturn(2);

        Logger logger = (Logger) LoggerFactory.getLogger(VestMailSamsungImporter.class);
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        logger.addAppender(appender);
        try {
            importer.importForUser(settings(true));
        } finally {
            logger.detachAppender(appender);
        }

        List<String> messages = appender.list.stream()
                .map(ILoggingEvent::getFormattedMessage)
                .collect(Collectors.toList());
        assertThat(messages).isNotEmpty();

        String recorded = messages.stream().filter(m -> m.contains("statement recorded")).findFirst()
                .orElseThrow();
        assertThat(recorded).contains("receivedAt=2026-11-05T00:03:00Z");
        assertThat(recorded).contains("kind=billing");
        assertThat(recorded).contains("usageMonth=2026-09");
        assertThat(recorded).contains("amount=632609");
        // m2: 청구서 로그에도 추출행수·신규저장수를 남긴다.
        assertThat(recorded).contains("rows=0");
        assertThat(recorded).contains("saved=0");
        // 이용기간·이메일 주소는 마스킹된다.
        assertThat(recorded).contains("****-**-**");
        assertThat(recorded).contains("***@***");
        assertThat(recorded).doesNotContain("a@b.com").doesNotContain("2026-10-05");

        String adopted = messages.stream().filter(m -> m.contains("detail adopted")).findFirst()
                .orElseThrow();
        assertThat(adopted).contains("receivedAt=2026-10-07T00:03:00Z");
        assertThat(adopted).contains("kind=detail");
        assertThat(adopted).contains("rows=3");
        assertThat(adopted).contains("saved=2");
    }

    @Test
    void billingOnlyLogSaysZeroTransactions() throws Exception {
        Path billingHtml = Files.createTempFile("samsung-billing-only", ".html");
        billingHtml.toFile().deleteOnExit();

        VestMailSamsungImporter importer = new VestMailSamsungImporter(
                cipher, ledger, statementLedger, settingsLedger, objectMapper,
                candidateDownloader(List.of(candidate(billingHtml, "삼성카드 이용대금 명세서",
                        Instant.parse("2026-11-05T00:03:00Z")))),
                new InMemoryCategoryClassifier(), "", 5) {
            @Override
            protected Extraction extractRows(Path htmlFile, String vestmailPassword, Long userId) {
                return new Extraction(List.of(), "billing", "2026-09-03", "2026-10-02", 632609);
            }
        };

        Logger logger = (Logger) LoggerFactory.getLogger(VestMailSamsungImporter.class);
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        logger.addAppender(appender);
        try {
            importer.importForUser(settings(true));
        } finally {
            logger.detachAppender(appender);
        }

        String summary = appender.list.stream()
                .map(ILoggingEvent::getFormattedMessage)
                .filter(m -> m.contains("billing-only"))
                .findFirst()
                .orElseThrow();
        assertThat(summary).contains("kind=billing");
        assertThat(summary).contains("632609 KRW recorded");
        assertThat(summary).contains("rows=0");
        assertThat(summary).contains("saved=0");
    }

    @Test
    void maskTitleHidesDigitsAndEmails() {
        assertThat(VestMailSamsungImporter.maskTitle("삼성카드 2026-10-05 이용대금 명세서"))
                .isEqualTo("삼성카드 ****-**-** 이용대금 명세서")
                .doesNotContain("2026");
        assertThat(VestMailSamsungImporter.maskTitle("문의 a@b.com 승인 1234"))
                .isEqualTo("문의 ***@*** 승인 ****");
        // m4: 연월만 있는 제목도 가린다. 2자리 월 단독 숫자("11월")는 건드리지 않는다.
        assertThat(VestMailSamsungImporter.maskTitle("삼성카드 2026-11 청구 안내 11월"))
                .isEqualTo("삼성카드 ****-** 청구 안내 11월")
                .doesNotContain("2026");
        assertThat(VestMailSamsungImporter.maskTitle("삼성카드 2026.11 청구 안내"))
                .isEqualTo("삼성카드 ****-** 청구 안내");
        assertThat(VestMailSamsungImporter.maskTitle(null)).isEqualTo("(no subject)");
    }

    @Test
    void allCandidatesFailingKeepsFailedStatus() throws Exception {
        Path html = Files.createTempFile("samsung-broken", ".html");
        html.toFile().deleteOnExit();

        VestMailSamsungImporter importer = new VestMailSamsungImporter(
                cipher, ledger, statementLedger, settingsLedger, objectMapper,
                candidateDownloader(List.of(candidate(html, "삼성카드 이용대금 명세서", null))),
                new InMemoryCategoryClassifier(), "", 5) {
            @Override
            protected Extraction extractRows(Path htmlFile, String vestmailPassword, Long userId) {
                throw new IllegalStateException("VestMail 복호화 실패");
            }
        };

        org.junit.jupiter.api.Assertions.assertThrows(RuntimeException.class,
                () -> importer.importForUser(settings(true)));

        ArgumentCaptor<CardEmailImportSettings> settingsCaptor =
                ArgumentCaptor.forClass(CardEmailImportSettings.class);
        verify(settingsLedger, times(1)).save(settingsCaptor.capture());
        assertThat(settingsCaptor.getValue().lastImportStatus()).isEqualTo("FAILED");
        verify(ledger, never()).addAll(any());
        verify(statementLedger, never()).upsert(any());
    }
}
