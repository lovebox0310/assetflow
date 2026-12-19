package com.assetflow.assets;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/** 인메모리 명세서 요약 원장 (§72). 테스트·CI 기본값. */
@Component
@Profile("!postgres")
public class InMemoryCardStatementLedger implements CardStatementLedger {

    private final List<StatementRow> rows = new ArrayList<>();
    private final AtomicLong nextId = new AtomicLong(1);

    /** §51 월 카드 금액에 쓰는 명세서 종류 — 상세내역서(detail)가 이 종류의 행을 덮으면 안 된다. */
    private static final String BILLING = "billing";

    @Override
    public List<StatementRow> inRange(String fromMonth, String toMonth) {
        synchronized (rows) {
            return rows.stream()
                    .filter(r -> r.usageMonth().compareTo(fromMonth) >= 0
                            && r.usageMonth().compareTo(toMonth) <= 0)
                    .sorted((a, b) -> {
                        int byMonth = a.usageMonth().compareTo(b.usageMonth());
                        return byMonth != 0 ? byMonth : a.cardCompany().compareTo(b.cardCompany());
                    })
                    .toList();
        }
    }

    @Override
    public void upsert(StatementRow row) {
        synchronized (rows) {
            for (int i = 0; i < rows.size(); i++) {
                StatementRow current = rows.get(i);
                if (current.cardCompany().equals(row.cardCompany())
                        && current.periodStart().equals(row.periodStart())
                        && current.periodEnd().equals(row.periodEnd())) {
                    // §135 보완: 저장된 청구서(billing)는 detail 로 덮지 않는다 —
                    // PostgresCardStatementLedger#UPSERT_SQL 가드와 같은 의미론.
                    if (BILLING.equals(current.kind()) && !BILLING.equals(row.kind())) {
                        return;
                    }
                    // SQL 의 COALESCE(EXCLUDED.row_count, 기존) 와 같은 의미론 —
                    // 모르는 값(null)이 이미 저장된 수를 지우지 않는다.
                    Integer rowCount = row.rowCount() == null ? current.rowCount() : row.rowCount();
                    rows.set(i, new StatementRow(current.id(), row.cardCompany(), row.kind(),
                            row.usageMonth(), row.periodStart(), row.periodEnd(), row.totalAmount(),
                            rowCount));
                    return;
                }
            }
            rows.add(new StatementRow(nextId.getAndIncrement(), row.cardCompany(), row.kind(),
                    row.usageMonth(), row.periodStart(), row.periodEnd(), row.totalAmount(),
                    row.rowCount()));
        }
    }
}
