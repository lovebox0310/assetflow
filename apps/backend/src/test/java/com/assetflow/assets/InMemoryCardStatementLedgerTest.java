package com.assetflow.assets;

import com.assetflow.expenses.InMemoryExpenseItemLedger;
import com.assetflow.expenses.MonthlyExpenseTotals;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 명세서 요약 저장 계층의 kind 가드 (§135 보완, B1).
 *
 * <p>`card_statements` 유니크 키는 {@code (user_id, card_company, period_start, period_end)}
 * 이고 kind 가 없다. 그래서 같은 이용기간의 상세내역서(detail)를 저장하면 청구서(billing)
 * 행이 덮인다. 덮이면 {@link MonthlyExpenseTotals} 가 그 카드사를 승인일 합계로 폴백해
 * 월 카드 금액이 틀어진다(이슈 #56 P0 재발). 저장 계층에서 청구서를 보호한다.</p>
 */
class InMemoryCardStatementLedgerTest {

    private static final String COMPANY = "삼성카드";
    private static final String START = "2026-12-03";
    private static final String END = "2027-01-02";

    private static CardStatementLedger.StatementRow row(String kind, long total) {
        return row(kind, START, END, total);
    }

    private static CardStatementLedger.StatementRow row(String kind, String start, String end, long total) {
        return new CardStatementLedger.StatementRow(0, COMPANY, kind, start.substring(0, 7),
                start, end, total);
    }

    @Test
    void rowCountIsStoredAndNullDoesNotEraseIt() {
        InMemoryCardStatementLedger ledger = new InMemoryCardStatementLedger();

        ledger.upsert(new CardStatementLedger.StatementRow(
                0, COMPANY, "billing", START.substring(0, 7), START, END, 500_000, 42));
        assertThat(ledger.inRange("2026-12", "2026-12").get(0).rowCount()).isEqualTo(42);

        // row_count 를 모르는 저장(기존 호출부)은 이미 저장된 수를 지우지 않는다.
        ledger.upsert(new CardStatementLedger.StatementRow(
                0, COMPANY, "billing", START.substring(0, 7), START, END, 510_000));
        assertThat(ledger.inRange("2026-12", "2026-12").get(0).rowCount()).isEqualTo(42);
    }

    @Test
    void billingSurvivesDetailForSamePeriod() {
        InMemoryCardStatementLedger ledger = new InMemoryCardStatementLedger();

        ledger.upsert(row("billing", 500_000));
        ledger.upsert(row("detail", 480_000));

        List<CardStatementLedger.StatementRow> stored = ledger.inRange("2026-12", "2026-12");
        assertThat(stored).hasSize(1);
        assertThat(stored.get(0).kind()).isEqualTo("billing");
        assertThat(stored.get(0).totalAmount()).isEqualTo(500_000);
    }

    @Test
    void billingWinsRegardlessOfOrder() {
        InMemoryCardStatementLedger ledger = new InMemoryCardStatementLedger();

        ledger.upsert(row("detail", 480_000));
        ledger.upsert(row("billing", 500_000));

        List<CardStatementLedger.StatementRow> stored = ledger.inRange("2026-12", "2026-12");
        assertThat(stored).hasSize(1);
        assertThat(stored.get(0).kind()).isEqualTo("billing");
        assertThat(stored.get(0).totalAmount()).isEqualTo(500_000);
    }

    @Test
    void differentPeriodsKeepBothRows() {
        InMemoryCardStatementLedger ledger = new InMemoryCardStatementLedger();

        ledger.upsert(row("billing", START, END, 500_000));
        ledger.upsert(row("detail", "2026-12-10", "2026-12-20", 480_000));

        List<CardStatementLedger.StatementRow> stored = ledger.inRange("2026-12", "2026-12");
        assertThat(stored).hasSize(2);
        assertThat(stored).extracting(CardStatementLedger.StatementRow::kind)
                .containsExactlyInAnyOrder("billing", "detail");
        assertThat(stored).extracting(CardStatementLedger.StatementRow::totalAmount)
                .containsExactlyInAnyOrder(500_000L, 480_000L);
    }

    @Test
    void billingAndDetailUpdatesStillWorkWithinSameKind() {
        InMemoryCardStatementLedger ledger = new InMemoryCardStatementLedger();

        ledger.upsert(row("billing", 500_000));
        ledger.upsert(row("billing", 510_000));
        assertThat(ledger.inRange("2026-12", "2026-12").get(0).totalAmount()).isEqualTo(510_000);

        InMemoryCardStatementLedger detailOnly = new InMemoryCardStatementLedger();
        detailOnly.upsert(row("detail", 480_000));
        detailOnly.upsert(row("detail", 470_000));
        List<CardStatementLedger.StatementRow> stored = detailOnly.inRange("2026-12", "2026-12");
        assertThat(stored).hasSize(1);
        assertThat(stored.get(0).kind()).isEqualTo("detail");
        assertThat(stored.get(0).totalAmount()).isEqualTo(470_000);
    }

    @Test
    void MonthlyCardAmountStaysStatementBacked() {
        InMemoryCardImportLedger cardLedger = new InMemoryCardImportLedger();
        InMemoryExpenseItemLedger itemLedger = new InMemoryExpenseItemLedger();
        InMemoryCardStatementLedger statementLedger = new InMemoryCardStatementLedger();

        // 승인일 합계는 청구액과 다르다 — 폴백하면 69,500 이 나온다.
        cardLedger.addAll(List.of(new CardImportLedger.ImportedRow(
                "a1", "2026-12-05", "가맹점", 69_500, 0, 69_500,
                "", "", "", "", "", "", COMPANY)));
        statementLedger.upsert(row("billing", 500_000));
        statementLedger.upsert(row("detail", 480_000));

        MonthlyExpenseTotals totals = new MonthlyExpenseTotals(cardLedger, itemLedger, statementLedger);
        MonthlyExpenseTotals.Totals t = totals.compute("2026-12");

        assertThat(t.cardSource()).isEqualTo(MonthlyExpenseTotals.CARD_SOURCE_STATEMENT);
        assertThat(t.cardSpend()).isEqualTo(500_000);
        assertThat(t.cardStatementTotal()).isEqualTo(500_000);
        assertThat(t.statementCount()).isEqualTo(1);
    }
}
