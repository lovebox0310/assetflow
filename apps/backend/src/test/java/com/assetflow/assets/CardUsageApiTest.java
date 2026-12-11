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
                .andReturn().getResponse().getContentAsString();

        com.fasterxml.jackson.databind.JsonNode data =
                new com.fasterxml.jackson.databind.ObjectMapper().readTree(body).path("data");
        long amountSum = 0;
        long billingSum = 0;
        long reflectedSum = 0;
        for (com.fasterxml.jackson.databind.JsonNode c : data.path("companies")) {
            amountSum += c.path("amount").asLong();
            billingSum += c.path("statement").path("totalAmount").asLong();
            reflectedSum += c.path("reflectedGross").asLong();
        }
        org.assertj.core.api.Assertions.assertThat(data.path("totals").path("source").asText())
                .isEqualTo("mixed");
        org.assertj.core.api.Assertions.assertThat(data.path("totals").path("amount").asLong())
                .isEqualTo(amountSum);
        org.assertj.core.api.Assertions.assertThat(data.path("totals").path("billingTotal").asLong())
                .isEqualTo(billingSum);
        org.assertj.core.api.Assertions.assertThat(data.path("totals").path("reflectedTotal").asLong())
                .isEqualTo(reflectedSum);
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
