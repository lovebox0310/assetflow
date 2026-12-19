package com.assetflow.assets;

import com.assetflow.auth.TokenService;
import com.assetflow.common.api.ApiExceptionHandler;
import com.assetflow.common.web.BearerTokenInterceptor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * §136 B안 — 서버가 명세서와 거래 행을 한 번에 합쳐 내려 준다.
 * 프론트는 기간 매칭·합산을 하지 않는다.
 */
class CardUsageApiTest {

    private static final String SECRET = "test-secret-0123456789-0123456789-0123456789";
    private static final String TOKEN = "Bearer " + new TokenService(SECRET).issue("user@example.com");

    private InMemoryCardImportLedger rows;
    private InMemoryCardStatementLedger statements;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        rows = new InMemoryCardImportLedger();
        statements = new InMemoryCardStatementLedger();
        mvc = MockMvcBuilders
                .standaloneSetup(new CardUsageController(new CardUsageService(rows, statements)))
                .setControllerAdvice(new ApiExceptionHandler())
                .addInterceptors(new BearerTokenInterceptor(new TokenService(SECRET)))
                .build();
    }

    @Test
    void statementRowsCountOnlyWithinPeriodEvenAcrossMonths() throws Exception {
        // 현대 청구서 10-02~11-03 — 10-01 행은 기간 밖, 10-31·11-02 는 기간 안.
        rows.addAll(List.of(
                row("h0", "2026-10-01", "현대가맹점", 10_000, "현대카드"),
                row("h1", "2026-10-31", "현대가맹점", 30_000, "현대카드"),
                row("h2", "2026-11-02", "현대가맹점", 40_000, "현대카드"),
                row("s1", "2026-10-15", "삼성가맹점", 7_000, "삼성카드")));
        statements.upsert(new CardStatementLedger.StatementRow(
                1, "현대카드", "billing", "2026-10", "2026-10-02", "2026-11-03", 90_000));

        mvc.perform(get("/api/v1/assets/card-usage?month=2026-10").header("Authorization", TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.month").value("2026-10"))
                // 표시 금액 = 청구액 + 명세서 없는 카드사의 승인일 합계(7,000).
                .andExpect(jsonPath("$.data.totals.amount").value(97_000))
                .andExpect(jsonPath("$.data.totals.billingTotal").value(90_000))
                .andExpect(jsonPath("$.data.totals.reflectedTotal").value(70_000))
                .andExpect(jsonPath("$.data.totals.pendingTotal").value(20_000))
                .andExpect(jsonPath("$.data.totals.source").value("mixed"))
                .andExpect(jsonPath("$.data.companies.length()").value(2))
                .andExpect(jsonPath("$.data.companies[0].cardCompany").value("현대카드"))
                .andExpect(jsonPath("$.data.companies[0].source").value("statement"))
                .andExpect(jsonPath("$.data.companies[0].amount").value(90_000))
                .andExpect(jsonPath("$.data.companies[0].statement.periodStart").value("2026-10-02"))
                .andExpect(jsonPath("$.data.companies[0].reflectedCount").value(2))
                .andExpect(jsonPath("$.data.companies[0].reflectedGross").value(70_000))
                .andExpect(jsonPath("$.data.companies[0].pending").value(20_000))
                .andExpect(jsonPath("$.data.companies[1].cardCompany").value("삼성카드"))
                .andExpect(jsonPath("$.data.companies[1].source").value("approval"))
                .andExpect(jsonPath("$.data.companies[1].amount").value(7_000))
                .andExpect(jsonPath("$.data.companies[1].pending").doesNotExist())
                .andExpect(jsonPath("$.data.companies[1].statement").doesNotExist());
    }

    @Test
    void companyWithoutStatementUsesApprovalAndKeepsRecentStatementForReference() throws Exception {
        rows.addAll(List.of(row("s1", "2026-11-10", "삼성가맹점", 12_000, "삼성카드")));
        // 이전 달 명세서 — 이 달 금액 근거로는 쓰지 않고 참고용으로만 내려 준다.
        statements.upsert(new CardStatementLedger.StatementRow(
                2, "삼성카드", "billing", "2026-10", "2026-10-03", "2026-11-02", 50_000));

        mvc.perform(get("/api/v1/assets/card-usage?month=2026-11").header("Authorization", TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totals.source").value("approval"))
                .andExpect(jsonPath("$.data.totals.amount").value(12_000))
                .andExpect(jsonPath("$.data.totals.billingTotal").value(0))
                .andExpect(jsonPath("$.data.companies[0].cardCompany").value("삼성카드"))
                .andExpect(jsonPath("$.data.companies[0].source").value("approval"))
                .andExpect(jsonPath("$.data.companies[0].lastApprovedAt").value("2026-11-10"))
                .andExpect(jsonPath("$.data.companies[0].recentStatement.totalAmount").value(50_000));
    }

    @Test
    void statementWithoutRowsStillReportsPending() throws Exception {
        statements.upsert(new CardStatementLedger.StatementRow(
                3, "삼성카드", "billing", "2026-11", "2026-11-03", "2026-12-02", 632_609));

        mvc.perform(get("/api/v1/assets/card-usage?month=2026-11").header("Authorization", TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totals.source").value("statement"))
                .andExpect(jsonPath("$.data.totals.amount").value(632_609))
                .andExpect(jsonPath("$.data.totals.reflectedTotal").value(0))
                .andExpect(jsonPath("$.data.totals.pendingTotal").value(632_609))
                .andExpect(jsonPath("$.data.companies[0].reflectedCount").value(0))
                .andExpect(jsonPath("$.data.companies[0].pending").value(632_609));
    }

    @Test
    void duplicateRowKeyIsCountedOnce() throws Exception {
        rows.addAll(List.of(
                row("dup", "2026-11-05", "현대가맹점", 10_000, "현대카드"),
                row("dup", "2026-11-05", "현대가맹점", 10_000, "현대카드")));
        statements.upsert(new CardStatementLedger.StatementRow(
                4, "현대카드", "billing", "2026-11", "2026-11-04", "2026-12-03", 25_000));

        mvc.perform(get("/api/v1/assets/card-usage?month=2026-11").header("Authorization", TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.companies[0].reflectedCount").value(1))
                .andExpect(jsonPath("$.data.companies[0].reflectedGross").value(10_000));
    }

    /**
     * 리뷰 #2 — mixed 응답의 합계는 카드사 행의 합과 정확히 같아야 한다.
     * 화면의 상단 숫자와 표를 서로 다른 규칙으로 계산하면 안 된다.
     */
    @Test
    void mixedTotalsEqualTheSumOfCompanyRows() throws Exception {
        rows.addAll(List.of(
                row("h1", "2026-10-31", "현대가맹점", 30_000, "현대카드"),
                row("s1", "2026-10-15", "삼성가맹점", 7_000, "삼성카드"),
                row("s2", "2026-10-16", "삼성가맹점", 3_000, "삼성카드")));
        statements.upsert(new CardStatementLedger.StatementRow(
                5, "현대카드", "billing", "2026-10", "2026-10-02", "2026-11-03", 90_000));

        String body = mvc.perform(get("/api/v1/assets/card-usage?month=2026-10")
                        .header("Authorization", TOKEN))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8);

        com.fasterxml.jackson.databind.JsonNode data =
                new com.fasterxml.jackson.databind.ObjectMapper().readTree(body).path("data");
        long amountSum = 0;
        long approvalSum = 0;
        long billingSum = 0;
        long reflectedSum = 0;
        for (com.fasterxml.jackson.databind.JsonNode c : data.path("companies")) {
            amountSum += c.path("amount").asLong();
            approvalSum += c.path("approvalAmount").asLong();
            billingSum += c.path("statement").path("totalAmount").asLong();
            reflectedSum += c.path("reflectedGross").asLong();
        }
        org.assertj.core.api.Assertions.assertThat(data.path("totals").path("source").asText())
                .isEqualTo("mixed");
        org.assertj.core.api.Assertions.assertThat(data.path("totals").path("amount").asLong())
                .isEqualTo(amountSum);
        org.assertj.core.api.Assertions.assertThat(data.path("totals").path("approvalTotal").asLong())
                .isEqualTo(approvalSum);
        org.assertj.core.api.Assertions.assertThat(data.path("totals").path("billingTotal").asLong())
                .isEqualTo(billingSum);
        org.assertj.core.api.Assertions.assertThat(data.path("totals").path("reflectedTotal").asLong())
                .isEqualTo(reflectedSum);
    }

    /**
     * 대표 숫자(승인일 합계)는 행의 승인일 사용액 합과 정확히 같고, 청구액과 섞이지 않는다.
     * 명세서 이용기간에 걸쳐 있어도 승인일이 다른 달이면 이번 달 승인 합계에서 빠진다.
     */
    @Test
    void approvalTotalIsTheSumOfCompanyApprovalAmountsExcludingOtherMonths() throws Exception {
        rows.addAll(List.of(
                row("h1", "2026-10-31", "현대가맹점", 80_000, "현대카드"),
                // 이용기간(09-15~10-14) 안이지만 9월 승인 — 이번 달 대표 숫자에서는 빠진다.
                row("h0", "2026-09-30", "현대가맹점", 999_000, "현대카드"),
                row("s1", "2026-10-03", "삼성가맹점", 46_400, "삼성카드")));
        statements.upsert(new CardStatementLedger.StatementRow(
                7, "현대카드", "billing", "2026-10", "2026-09-15", "2026-10-14", 412_300));

        String body = mvc.perform(get("/api/v1/assets/card-usage?month=2026-10")
                        .header("Authorization", TOKEN))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8);

        com.fasterxml.jackson.databind.JsonNode data =
                new com.fasterxml.jackson.databind.ObjectMapper().readTree(body).path("data");
        long approvalSum = 0;
        for (com.fasterxml.jackson.databind.JsonNode c : data.path("companies")) {
            approvalSum += c.path("approvalAmount").asLong();
        }
        // 80,000 + 46,400 — 9월 승인 999,000 은 빠진다.
        org.assertj.core.api.Assertions.assertThat(data.path("totals").path("approvalTotal").asLong())
                .isEqualTo(126_400)
                .isEqualTo(approvalSum);
        // 기존 호환 필드(청구액 중심 합계)는 그대로 유지된다.
        org.assertj.core.api.Assertions.assertThat(data.path("totals").path("amount").asLong())
                .isEqualTo(458_700);
        org.assertj.core.api.Assertions.assertThat(data.path("totals").path("billingTotal").asLong())
                .isEqualTo(412_300);
    }

    /** 수집 범위(coverage): 카드사·출처별 min/max·건수와 부분 수집 판정. */
    @Test
    void coverageReportsPerSourceRangesAndIsCompleteWhenItReachesTheStatementEnd() throws Exception {
        rows.addAll(List.of(
                row("h1", "2026-10-10", "현대가맹점", 30_000, "현대카드"),
                row("h2", "2026-10-18", "현대가맹점", 20_000, "현대카드")));
        statements.upsert(new CardStatementLedger.StatementRow(
                10, "현대카드", "billing", "2026-10", "2026-10-02", "2026-10-20", 50_000, 2));

        mvc.perform(get("/api/v1/assets/card-usage?month=2026-10").header("Authorization", TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.companies[0].coverage.rowCount").value(2))
                .andExpect(jsonPath("$.data.companies[0].coverage.from").value("2026-10-10"))
                .andExpect(jsonPath("$.data.companies[0].coverage.to").value("2026-10-18"))
                // 기간 끝(10-20)과 2일 차이 — 유예 3일 안이라 정상이다.
                .andExpect(jsonPath("$.data.companies[0].coverage.partial").value(false))
                .andExpect(jsonPath("$.data.companies[0].coverage.sources[0].source").value("csv"))
                .andExpect(jsonPath("$.data.companies[0].coverage.sources[0].count").value(2))
                .andExpect(jsonPath("$.data.companies[0].coverage.sources[0].from").value("2026-10-10"))
                .andExpect(jsonPath("$.data.companies[0].coverage.sources[0].to").value("2026-10-18"));
    }

    @Test
    void coverageIsPartialWhenRowsStopMoreThanGraceDaysBeforeStatementEnd() throws Exception {
        rows.addAll(List.of(row("h1", "2026-10-10", "현대가맹점", 30_000, "현대카드")));
        statements.upsert(new CardStatementLedger.StatementRow(
                11, "현대카드", "billing", "2026-10", "2026-10-02", "2026-10-20", 50_000, 2));

        mvc.perform(get("/api/v1/assets/card-usage?month=2026-10").header("Authorization", TOKEN))
                .andExpect(status().isOk())
                // 수집 끝 10-10, 기간 끝 10-20 — 10일 차이라 일부 수집이다.
                .andExpect(jsonPath("$.data.companies[0].coverage.to").value("2026-10-10"))
                .andExpect(jsonPath("$.data.companies[0].coverage.partial").value(true));
    }

    /** 리뷰 #3 — 명세서가 있는 카드사의 마지막 승인일은 이용기간 안에서만 고른다. */
    @Test
    void lastApprovedAtForStatementCompanyStaysInsidePeriod() throws Exception {
        rows.addAll(List.of(
                row("h1", "2026-10-20", "현대가맹점", 10_000, "현대카드"),
                row("h2", "2026-10-25", "현대가맹점", 20_000, "현대카드")));
        // 이용기간은 10-02~10-20 — 10-25 행은 달력 월에는 있지만 기간 밖이다.
        statements.upsert(new CardStatementLedger.StatementRow(
                6, "현대카드", "billing", "2026-10", "2026-10-02", "2026-10-20", 30_000));

        mvc.perform(get("/api/v1/assets/card-usage?month=2026-10").header("Authorization", TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.companies[0].reflectedCount").value(1))
                .andExpect(jsonPath("$.data.companies[0].lastApprovedAt").value("2026-10-20"));
    }

    /** 리뷰 #4 — 0원 청구서는 월 금액 근거로 쓰지 않는다(승인일 폴백). */
    @Test
    void zeroAmountStatementIsIgnored() throws Exception {
        rows.addAll(List.of(row("s1", "2026-10-05", "삼성가맹점", 7_000, "삼성카드")));
        statements.upsert(new CardStatementLedger.StatementRow(
                7, "삼성카드", "billing", "2026-10", "2026-10-03", "2026-11-02", 0));

        mvc.perform(get("/api/v1/assets/card-usage?month=2026-10").header("Authorization", TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totals.source").value("approval"))
                .andExpect(jsonPath("$.data.totals.billingTotal").value(0))
                .andExpect(jsonPath("$.data.companies[0].source").value("approval"))
                .andExpect(jsonPath("$.data.companies[0].amount").value(7_000))
                .andExpect(jsonPath("$.data.companies[0].statement").doesNotExist());
    }

    /**
     * §136 후속 — 대시보드 월별 시계열은 명세서 기간 기준이고, 본인/가족 배분 합이 청구액과 같다.
     */
    @Test
    void monthlySeriesSplitsStatementByRelationWithinPeriod() throws Exception {
        rows.addAll(List.of(
                row("h1", "2026-10-05", "현대가맹점", 30_000, "현대카드"),
                row("h2", "2026-10-06", "현대가맹점", 10_000, "현대카드")));
        // 두 번째 행만 가족으로 바꾼다.
        rows = new InMemoryCardImportLedger();
        rows.addAll(List.of(
                new CardImportLedger.ImportedRow("h1", "2026-10-05", "현대가맹점",
                        27_273, 2_727, 30_000, "", "", "", "", "", "본인", "현대카드"),
                new CardImportLedger.ImportedRow("h2", "2026-10-06", "현대가맹점",
                        9_091, 909, 10_000, "", "", "", "", "", "가족", "현대카드"),
                row("s1", "2026-10-20", "삼성가맹점", 7_000, "삼성카드")));
        mvc = MockMvcBuilders
                .standaloneSetup(new CardUsageController(new CardUsageService(rows, statements)))
                .setControllerAdvice(new ApiExceptionHandler())
                .addInterceptors(new BearerTokenInterceptor(new TokenService(SECRET)))
                .build();
        statements.upsert(new CardStatementLedger.StatementRow(
                8, "현대카드", "billing", "2026-10", "2026-10-02", "2026-10-15", 100_001));

        String body = mvc.perform(get("/api/v1/assets/card-usage/monthly?from=2026-10&to=2026-10")
                        .header("Authorization", TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(3))
                .andReturn().getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8);

        com.fasterxml.jackson.databind.JsonNode data =
                new com.fasterxml.jackson.databind.ObjectMapper().readTree(body).path("data");
        long self = 0;
        long family = 0;
        long samsung = 0;
        for (com.fasterxml.jackson.databind.JsonNode c : data) {
            String company = c.path("cardCompany").asText();
            String relation = c.path("memberRelation").asText();
            long amount = c.path("grossAmount").asLong();
            if ("현대카드".equals(company) && "본인".equals(relation)) self = amount;
            if ("현대카드".equals(company) && "가족".equals(relation)) family = amount;
            if ("삼성카드".equals(company)) samsung = amount;
        }
        // 청구액 100,001 을 기간 내 거래 비율(30,000 : 10,000)로 나눈 값.
        org.assertj.core.api.Assertions.assertThat(self).isEqualTo(75_001);
        org.assertj.core.api.Assertions.assertThat(family).isEqualTo(25_000);
        org.assertj.core.api.Assertions.assertThat(self + family).isEqualTo(100_001);
        // 명세서가 없는 카드사는 그 달 승인일 합계 그대로다.
        org.assertj.core.api.Assertions.assertThat(samsung).isEqualTo(7_000);
    }

    @Test
    void invalidMonthIsRejected() throws Exception {
        mvc.perform(get("/api/v1/assets/card-usage?month=2026-13").header("Authorization", TOKEN))
                .andExpect(status().isBadRequest());
    }

    private static CardImportLedger.ImportedRow row(String key, String approvedAt, String merchant,
                                                    long gross, String company) {
        long vat = Math.round(gross * 0.1);
        return new CardImportLedger.ImportedRow(key, approvedAt, merchant,
                gross - vat, vat, gross, "", "", "", "", "", "본인", company);
    }
}
