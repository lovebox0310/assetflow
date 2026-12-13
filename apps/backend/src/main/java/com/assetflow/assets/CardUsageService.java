package com.assetflow.assets;

import com.assetflow.expenses.MonthlyExpenseTotals;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 월별 카드 사용 요약 (§136 B안).
 *
 * <p>화면이 월별 카드 행과 명세서를 <b>각각 받아 클라이언트에서 합치던</b> 계산을 서버로 옮겼다.
 * 기간·명세서 매칭과 합산 규칙은 여기 한 곳에서만 결정한다 — 프론트는 받은 값만 그린다.</p>
 *
 * <p>규칙(프론트 A안과 같은 의미론):</p>
 * <ul>
 *   <li>명세서: {@code kind='billing'} 이고 {@code usage_month=month} 인 행을 카드사별 1건(최신 기간).</li>
 *   <li>거래 반영: 같은 카드사의 행 중 승인일이 {@code periodStart~periodEnd}(양끝 포함) 인 합계.</li>
 *   <li>중복: {@code row_key} 는 한 번만 센다.</li>
 *   <li>명세서가 없는 카드사: 그 달(달력 월) 승인일 합계. {@code pending} 은 null.</li>
 *   <li>카드사별 출처 판정은 {@link MonthlyExpenseTotals#cardSourceOf} 를 그대로 쓴다
 *       (대시보드·지출 스냅샷과 같은 규칙 → 화면 숫자가 어긋나지 않는다).</li>
 * </ul>
 *
 * <p>조회는 두 번이다: 명세서 1회(최근 3개월 — 명세서 없는 카드사의 참고용 포함),
 * 대상 기간 행 1회. 카드사별로 다시 조회하지 않는다(N+1 없음).</p>
 */
@Service
public class CardUsageService {

    /** 월 금액에 쓰는 명세서 종류 — 정기 청구서. detail 은 기간 한정 상세내역서다. */
    private static final String BILLING = "billing";

    /** 최근 명세서 참고 범위(개월). 프론트가 이전에 3개월치를 읽던 것과 같다. */
    private static final int RECENT_MONTHS = 3;

    private final CardImportLedger cardLedger;
    private final CardStatementLedger statementLedger;

    public CardUsageService(CardImportLedger cardLedger, CardStatementLedger statementLedger) {
        this.cardLedger = cardLedger;
        this.statementLedger = statementLedger;
    }

    /** 명세서 요약 — 기존 {@code CardStatement} 응답과 같은 모양(id 포함). */
    public record StatementView(long id, String kind, String usageMonth,
                                String periodStart, String periodEnd, long totalAmount) {}

    /**
     * @param amount          기존 "금액" — 명세서가 있으면 청구액, 없으면 승인일 합계
     * @param approvalAmount  선택한 달(달력 월)의 승인일 기준 합계 — 화면의 대표 행 값
     * @param source          카드사별 근거: statement / approval
     * @param reflectedCount  같은 기간 거래 건수(명세서가 없으면 0)
     * @param reflectedGross  같은 기간 거래 합계(명세서가 없으면 0)
     * @param pending         청구액 − 거래 반영. 명세서가 없으면 null
     */
    /** 명세서 기간 끝과 수집 끝의 허용 간격(일) — 주말·익일 매입·늦은 전표를 흡수한다. */
    static final int PARTIAL_GRACE_DAYS = 3;

    /** 카드사·출처별 수집 범위 — 화면 "수집 N건 · M.DD까지 · 출처"의 근거. */
    public record SourceView(String source, int count, String from, String to, String lastIngestedAt) {}

    /**
     * 카드사 수집 범위. {@code partial} 은 명세서 이용기간 끝과 실제 수집 끝을 비교한 값이다
     * (유예 {@value #PARTIAL_GRACE_DAYS}일, 명세서가 없으면 항상 false).
     */
    public record CoverageView(int rowCount, String from, String to, String lastIngestedAt,
                               boolean partial, List<SourceView> sources) {}

    public record CompanyView(String cardCompany, String source, long amount, long approvalAmount,
                              StatementView statement, int reflectedCount, long reflectedGross,
                              Long pending, String lastApprovedAt, StatementView recentStatement,
                              CoverageView coverage) {}

    /**
     * @param amount         카드사 금액의 합(명세서가 있으면 청구액) — 기존 호환 필드
     * @param approvalTotal  승인일 합계의 합 — 화면 상단 대표 숫자
     * @param billingTotal   명세서 청구액 합(명세서가 있는 카드사만)
     * @param reflectedTotal 명세서 기간 안 거래 합계
     * @param pendingTotal   청구액 − 거래 반영
     * @param source         statement / mixed / approval
     */
    public record Totals(long amount, long approvalTotal, long billingTotal, long reflectedTotal,
                         long pendingTotal, String source) {}

    public record CardUsage(String month, Totals totals, List<CompanyView> companies) {}

    /** @param month "YYYY-MM" (명세서 usage_month = 이용기간 시작 월과 맞춘다) */
    public CardUsage compute(String month) {
        YearMonth ym = YearMonth.parse(month);
        String monthStart = month + "-01";
        String monthEnd = ym.atEndOfMonth().toString();
        String recentFrom = ym.minusMonths(RECENT_MONTHS - 1L).toString();

        Map<String, CardStatementLedger.StatementRow> billing = new LinkedHashMap<>();
        Map<String, CardStatementLedger.StatementRow> recentBefore = new LinkedHashMap<>();
        for (CardStatementLedger.StatementRow s : statementLedger.inRange(recentFrom, month)) {
            // 0원 이하 청구서는 월 금액 근거가 아니다 — 맵에 넣으면 조회 범위만 넓어진다.
            if (!BILLING.equals(s.kind()) || s.totalAmount() <= 0) {
                continue;
            }
            String company = MonthlyExpenseTotals.companyKey(s.cardCompany());
            Map<String, CardStatementLedger.StatementRow> target =
                    month.equals(s.usageMonth()) ? billing : recentBefore;
            CardStatementLedger.StatementRow current = target.get(company);
            if (current == null || s.periodEnd().compareTo(current.periodEnd()) > 0) {
                target.put(company, s);
            }
        }

        /*
         * 조회 범위 = 이 달 ∪ 명세서 이용기간. 현대처럼 11-04~12-03 이면 12월 행까지 한 번에 읽는다.
         * 명세서가 없으면 이 달만 읽는다.
         */
        String fromDate = monthStart;
        String toDate = monthEnd;
        for (CardStatementLedger.StatementRow s : billing.values()) {
            if (s.periodStart().compareTo(fromDate) < 0) {
                fromDate = s.periodStart();
            }
            if (s.periodEnd().compareTo(toDate) > 0) {
                toDate = s.periodEnd();
            }
        }

        Map<String, CardImportLedger.ImportedRow> byKey = new LinkedHashMap<>();
        for (CardImportLedger.ImportedRow r : cardLedger.inRange(fromDate, toDate)) {
            byKey.putIfAbsent(r.rowKey(), r);
        }
        List<CardImportLedger.ImportedRow> rows = new ArrayList<>(byKey.values());

        Map<String, Long> approvalByCompany = new LinkedHashMap<>();
        Map<String, String> lastApprovedByCompany = new LinkedHashMap<>();
        for (CardImportLedger.ImportedRow r : rows) {
            if (r.approvedAt() == null || !r.approvedAt().startsWith(month)) {
                continue;
            }
            String company = MonthlyExpenseTotals.companyKey(r.cardCompany());
            approvalByCompany.merge(company, r.grossAmount(), Long::sum);
            String last = lastApprovedByCompany.get(company);
            if (last == null || r.approvedAt().compareTo(last) > 0) {
                lastApprovedByCompany.put(company, r.approvedAt());
            }
        }

        Map<String, CardImportLedger.Coverage> coverageByCompany = new LinkedHashMap<>();
        for (CardImportLedger.Coverage c : cardLedger.coverage()) {
            coverageByCompany.put(c.cardCompany(), c);
        }

        Set<String> companies = new LinkedHashSet<>(billing.keySet());
        companies.addAll(approvalByCompany.keySet());

        List<CompanyView> views = new ArrayList<>();
        long amountTotal = 0;
        long approvalTotal = 0;
        long billingTotal = 0;
        long reflectedTotal = 0;
        int statementCompanies = 0;

        for (String company : companies) {
            CardStatementLedger.StatementRow statement = billing.get(company);
            long approvalAmount = approvalByCompany.getOrDefault(company, 0L);
            // 총액 0 인 청구서는 월 금액 근거로 쓰지 않는다 — MonthlyExpenseTotals 와 같은 판정.
            if (statement == null) {
                views.add(new CompanyView(company, MonthlyExpenseTotals.CARD_SOURCE_APPROVAL,
                        approvalAmount, approvalAmount, null, 0, 0L, null,
                        lastApprovedByCompany.get(company), view(recentBefore.get(company)),
                        coverageView(coverageByCompany.get(company), null, 0)));
                amountTotal += approvalAmount;
                approvalTotal += approvalAmount;
                continue;
            }

            int count = 0;
            long reflected = 0;
            String lastInPeriod = null;
            for (CardImportLedger.ImportedRow r : rows) {
                if (!company.equals(MonthlyExpenseTotals.companyKey(r.cardCompany()))) {
                    continue;
                }
                String at = r.approvedAt();
                if (at == null || at.compareTo(statement.periodStart()) < 0
                        || at.compareTo(statement.periodEnd()) > 0) {
                    continue;
                }
                count += 1;
                reflected += r.grossAmount();
                if (lastInPeriod == null || at.compareTo(lastInPeriod) > 0) {
                    lastInPeriod = at;
                }
            }

            views.add(new CompanyView(company, MonthlyExpenseTotals.CARD_SOURCE_STATEMENT,
                    statement.totalAmount(), approvalAmount, view(statement), count, reflected,
                    statement.totalAmount() - reflected, lastInPeriod, null,
                    coverageView(coverageByCompany.get(company), statement, count)));
            amountTotal += statement.totalAmount();
            approvalTotal += approvalAmount;
            billingTotal += statement.totalAmount();
            reflectedTotal += reflected;
            statementCompanies += 1;
        }

        views.sort(Comparator.comparingLong(CompanyView::amount).reversed()
                .thenComparing(CompanyView::cardCompany));

        String source = MonthlyExpenseTotals.cardSourceOf(companies.size(), statementCompanies);
        Totals totals = new Totals(amountTotal, approvalTotal, billingTotal, reflectedTotal,
                billingTotal - reflectedTotal, source);
        return new CardUsage(month, totals, views);
    }


    /** 대시보드 차트용 월별 행 — 카드사 × 본인/가족 금액(청구액 기준). */
    public record MonthlyRow(String month, String cardCompany, String memberRelation,
                             int count, long grossAmount) {}

    /**
     * 대시보드 "카드별 본인·가족 사용 내역"의 월별 시계열 (§136 후속).
     *
     * <p>기존 {@code by-card}(달력 월 승인일 합계)와 달리 **명세서 이용기간**으로 자른다 —
     * 같은 달을 보는 카드내역 화면과 숫자가 일치해야 하기 때문이다. 규칙은 {@link #compute} 와 같다.</p>
     *
     * <p>명세서가 있는 카드사는 청구액이 대표값이다. 본인/가족 세그먼트는 그 기간에 저장된
     * 거래 행의 비율로 나눠 배분하고, 배분 합은 청구액과 정확히 같게 맞춘다(반올림 오차는 가족 쪽에서 흡수).
     * 거래 행이 하나도 없으면 전액 본인으로 둔다.</p>
     *
     * <p>조회는 두 번: 명세서 1회, 대상 기간 행 1회.</p>
     */
    public List<MonthlyRow> monthly(String fromMonth, String toMonth) {
        YearMonth from = YearMonth.parse(fromMonth);
        YearMonth to = YearMonth.parse(toMonth);
        List<String> months = new ArrayList<>();
        for (YearMonth m = from; !m.isAfter(to); m = m.plusMonths(1)) {
            months.add(m.toString());
        }

        Map<String, Map<String, CardStatementLedger.StatementRow>> billingByMonth = new LinkedHashMap<>();
        for (CardStatementLedger.StatementRow s : statementLedger.inRange(fromMonth, toMonth)) {
            if (!BILLING.equals(s.kind()) || s.totalAmount() <= 0) {
                continue;
            }
            String month = s.usageMonth();
            if (!months.contains(month)) {
                continue;
            }
            String company = MonthlyExpenseTotals.companyKey(s.cardCompany());
            Map<String, CardStatementLedger.StatementRow> byCompany =
                    billingByMonth.computeIfAbsent(month, k -> new LinkedHashMap<>());
            CardStatementLedger.StatementRow current = byCompany.get(company);
            if (current == null || s.periodEnd().compareTo(current.periodEnd()) > 0) {
                byCompany.put(company, s);
            }
        }

        String fromDate = fromMonth + "-01";
        String toDate = to.atEndOfMonth().toString();
        for (Map<String, CardStatementLedger.StatementRow> byCompany : billingByMonth.values()) {
            for (CardStatementLedger.StatementRow s : byCompany.values()) {
                if (s.periodStart().compareTo(fromDate) < 0) {
                    fromDate = s.periodStart();
                }
                if (s.periodEnd().compareTo(toDate) > 0) {
                    toDate = s.periodEnd();
                }
            }
        }

        Map<String, CardImportLedger.ImportedRow> byKey = new LinkedHashMap<>();
        for (CardImportLedger.ImportedRow r : cardLedger.inRange(fromDate, toDate)) {
            byKey.putIfAbsent(r.rowKey(), r);
        }
        List<CardImportLedger.ImportedRow> rows = new ArrayList<>(byKey.values());

        List<MonthlyRow> out = new ArrayList<>();
        for (String month : months) {
            Map<String, CardStatementLedger.StatementRow> statements =
                    billingByMonth.getOrDefault(month, Map.of());

            // 회사별 (본인, 가족) 누적 — 명세서는 이용기간, 없으면 달력 월.
            Map<String, long[]> byRelation = new LinkedHashMap<>();
            Map<String, int[]> countByRelation = new LinkedHashMap<>();
            Set<String> companies = new LinkedHashSet<>();

            for (CardImportLedger.ImportedRow r : rows) {
                String company = MonthlyExpenseTotals.companyKey(r.cardCompany());
                String at = r.approvedAt();
                if (at == null) {
                    continue;
                }
                CardStatementLedger.StatementRow statement = statements.get(company);
                boolean inWindow = statement != null
                        ? at.compareTo(statement.periodStart()) >= 0 && at.compareTo(statement.periodEnd()) <= 0
                        : at.startsWith(month);
                if (!inWindow) {
                    continue;
                }
                companies.add(company);
                int index = "가족".equals(r.memberRelation()) ? 1 : 0;
                byRelation.computeIfAbsent(company, k -> new long[2])[index] += r.grossAmount();
                countByRelation.computeIfAbsent(company, k -> new int[2])[index] += 1;
            }
            companies.addAll(statements.keySet());

            for (String company : companies) {
                long[] relation = byRelation.getOrDefault(company, new long[2]);
                int[] counts = countByRelation.getOrDefault(company, new int[2]);
                CardStatementLedger.StatementRow statement = statements.get(company);
                long self;
                long family;
                if (statement != null) {
                    // 청구액을 기간 내 거래 비율로 배분한다 — 합계는 청구액과 정확히 일치.
                    long sum = relation[0] + relation[1];
                    if (sum <= 0) {
                        self = statement.totalAmount();
                        family = 0;
                    } else {
                        self = Math.round((double) statement.totalAmount() * relation[0] / sum);
                        family = statement.totalAmount() - self;
                    }
                } else {
                    self = relation[0];
                    family = relation[1];
                }
                if (self != 0 || counts[0] > 0) {
                    out.add(new MonthlyRow(month, company, "본인", counts[0], self));
                }
                if (family != 0 || counts[1] > 0) {
                    out.add(new MonthlyRow(month, company, "가족", counts[1], family));
                }
            }
        }
        return out;
    }

    private static CoverageView coverageView(CardImportLedger.Coverage coverage,
                                             CardStatementLedger.StatementRow statement,
                                             int reflectedCount) {
        if (coverage == null) {
            return new CoverageView(0, null, null, null, false, List.of());
        }
        List<SourceView> sources = coverage.sources().stream()
                .map(s -> new SourceView(s.source(), s.count(), s.from(), s.to(), s.lastIngestedAt()))
                .toList();
        return new CoverageView(coverage.rowCount(), coverage.from(), coverage.to(),
                coverage.lastIngestedAt(), isPartial(statement, coverage.to(), reflectedCount), sources);
    }

    /**
     * 명세서가 있는 카드사의 수집이 그 명세서 이용기간을 다 덮지 못했는지.
     * <ul>
     *   <li>거래 행이 하나도 없으면 일부(0건).</li>
     *   <li>수집 끝이 기간 끝보다 {@value #PARTIAL_GRACE_DAYS}일 <b>초과</b>로 이르면 일부.
     *       정확히 3일 차이는 정상으로 본다(주말·익일 매입·늦은 전표).</li>
     * </ul>
     */
    static boolean isPartial(CardStatementLedger.StatementRow statement, String coverageTo, int reflectedCount) {
        if (statement == null) {
            return false;
        }
        if (reflectedCount == 0) {
            return true;
        }
        if (coverageTo == null) {
            return false;
        }
        LocalDate periodEnd = LocalDate.parse(statement.periodEnd());
        LocalDate covered = LocalDate.parse(coverageTo);
        return ChronoUnit.DAYS.between(covered, periodEnd) > PARTIAL_GRACE_DAYS;
    }

    private static StatementView view(CardStatementLedger.StatementRow row) {
        if (row == null) {
            return null;
        }
        return new StatementView(row.id(), row.kind(), row.usageMonth(),
                row.periodStart(), row.periodEnd(), row.totalAmount());
    }
}
