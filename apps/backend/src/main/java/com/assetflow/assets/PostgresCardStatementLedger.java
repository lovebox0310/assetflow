package com.assetflow.assets;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.Date;
import java.util.List;

/** PostgreSQL 명세서 요약 원장 (§72). postgres 프로필에서만 활성화. */
@Component
@Profile("postgres")
public class PostgresCardStatementLedger implements CardStatementLedger {

    private static final Logger log = LoggerFactory.getLogger(PostgresCardStatementLedger.class);

    /**
     * §135 보완: 유니크 키가 {@code (user_id, card_company, period_start, period_end)} 이고
     * kind 가 없어서, 같은 기간의 detail 이 청구서(billing) 행을 덮어쓸 수 있었다. 덮이면
     * §51 월 카드 금액이 승인일 합계로 폴백한다. 그래서 저장 계층에서 막는다 —
     * <b>기존 행이 billing 이면 detail 로 덮지 않고, 새 행이 billing 이면 언제나 갱신</b>한다.
     * (billing↔billing, detail↔detail 갱신은 종전대로 동작한다.)
     */
    static final String UPSERT_SQL = """
            INSERT INTO card_statements
                (user_id, card_company, kind, usage_month, period_start, period_end, total_amount, row_count)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT (user_id, card_company, period_start, period_end) DO UPDATE SET
                kind = EXCLUDED.kind,
                usage_month = EXCLUDED.usage_month,
                total_amount = EXCLUDED.total_amount,
                row_count = COALESCE(EXCLUDED.row_count, card_statements.row_count),
                updated_at = now()
            WHERE card_statements.kind <> 'billing' OR EXCLUDED.kind = 'billing'
            """;

    private final JdbcTemplate jdbc;
    private final long userId;

    public PostgresCardStatementLedger(JdbcTemplate jdbc,
                                       @Value("${app.owner-email:user@example.com}") String ownerEmail) {
        this.jdbc = jdbc;
        this.userId = jdbc.queryForObject(
                "SELECT id FROM users WHERE email = ?", Long.class, ownerEmail);
    }

    private static StatementRow map(java.sql.ResultSet rs, int n) throws java.sql.SQLException {
        return new StatementRow(
                rs.getLong("id"),
                rs.getString("card_company"),
                rs.getString("kind"),
                rs.getString("usage_month"),
                rs.getDate("period_start").toLocalDate().toString(),
                rs.getDate("period_end").toLocalDate().toString(),
                rs.getLong("total_amount"),
                rs.getObject("row_count", Integer.class));
    }

    @Override
    public List<StatementRow> inRange(String fromMonth, String toMonth) {
        return jdbc.query("""
                SELECT id, card_company, kind, usage_month, period_start, period_end, total_amount, row_count
                FROM card_statements
                WHERE user_id = ? AND usage_month BETWEEN ? AND ?
                ORDER BY usage_month, card_company
                """, PostgresCardStatementLedger::map, userId, fromMonth, toMonth);
    }

    @Override
    public void upsert(StatementRow row) {
        int affected = jdbc.update(UPSERT_SQL, userId, row.cardCompany(), row.kind(), row.usageMonth(),
                Date.valueOf(row.periodStart()), Date.valueOf(row.periodEnd()), row.totalAmount(),
                row.rowCount());
        if (affected == 0) {
            // ON CONFLICT DO UPDATE 가 가드에 걸려 거부됐다 — 같은 기간의 청구서가 이미 있다.
            // 운영자가 "detail 요약도 저장됐다"고 오해하지 않도록 남긴다(카드사·기간만).
            log.info("card statement skipped — billing exists for the same period "
                            + "(company={}, period={}~{}, incomingKind={})",
                    row.cardCompany(), row.periodStart(), row.periodEnd(), row.kind());
        }
    }
}
