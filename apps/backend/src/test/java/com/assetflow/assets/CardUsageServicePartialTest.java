package com.assetflow.assets;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** 수집 범위의 부분 판정 경계 — 유예 3일. */
class CardUsageServicePartialTest {

    private static CardStatementLedger.StatementRow statement(String periodEnd) {
        return new CardStatementLedger.StatementRow(
                0, "현대카드", "billing", "2026-10", "2026-10-02", periodEnd, 100_000, 1);
    }

    @Test
    void exactlyGraceDaysIsNotPartial() {
        // 기간 끝 10-20, 수집 끝 10-17 → 정확히 3일 차이는 정상(주말·익일 매입).
        assertThat(CardUsageService.isPartial(statement("2026-10-20"), "2026-10-17", 1)).isFalse();
    }

    @Test
    void oneDayBeyondGraceIsPartial() {
        // 4일 차이 → 일부.
        assertThat(CardUsageService.isPartial(statement("2026-10-20"), "2026-10-16", 1)).isTrue();
    }

    @Test
    void coverageReachingOrPassingTheEndIsNotPartial() {
        assertThat(CardUsageService.isPartial(statement("2026-10-20"), "2026-10-20", 1)).isFalse();
        assertThat(CardUsageService.isPartial(statement("2026-10-20"), "2026-11-05", 1)).isFalse();
    }

    @Test
    void noStatementIsNeverPartial() {
        assertThat(CardUsageService.isPartial(null, "2026-10-01", 0)).isFalse();
    }

    @Test
    void zeroRowsInTheStatementPeriodIsPartial() {
        // 명세서가 있는데 그 기간 거래 행이 하나도 없으면 일부다.
        assertThat(CardUsageService.isPartial(statement("2026-10-20"), "2026-10-20", 0)).isTrue();
    }
}
