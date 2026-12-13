package com.assetflow.assets;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * {@link PostgresCardStatementLedger} 의 kind 가드 SQL 을 <b>실제 PostgreSQL</b> 로 검증한다
 * (§135 보완, B1).
 *
 * <p>{@code card_statements} 의 유니크 키는 {@code (user_id, card_company, period_start,
 * period_end)} 이고 kind 가 없다. 같은 이용기간의 상세내역서(detail)를 저장하면 청구서(billing)
 * 행이 덮여 §51 월 카드 금액이 승인일 합계로 폴백한다. 여기서는 {@link PostgresTestCluster} 가
 * 띄운 일회용 클러스터에 {@code apps/backend/db/schema.sql} 을 그대로 적용하고, 실제
 * {@code ON CONFLICT ... DO UPDATE ... WHERE} 실행 결과를 확인한다.</p>
 *
 * <p>PostgreSQL 바이너리가 없는 환경에서는 <b>skip</b> 된다(실패 아님). 같은 클래스의 SQL 텍스트
 * 검증도 클러스터를 쓰므로 그 환경에서는 함께 skip 된다 — 실 DB 실행이 우선이다.</p>
 */
class PostgresCardStatementLedgerTest {

    private static final String OWNER_EMAIL = "postgres-statement-test@example.com";
    private static final long OWNER_ID = 1L;
    private static final String COMPANY = "삼성카드";
    private static final String START = "2026-12-03";
    private static final String END = "2027-01-02";

    private static PostgresTestCluster cluster;
    private static JdbcTemplate jdbc;
    private static CardStatementLedger ledger;

    @BeforeAll
    static void startCluster() throws Exception {
        Optional<Path> binDir = PostgresTestCluster.findBinDir();
        Assumptions.assumeTrue(binDir.isPresent(),
                "PostgreSQL 바이너리가 없어 실 DB 통합 테스트를 건너뜁니다 "
                        + "(PG_BIN 환경변수 또는 /usr/lib/postgresql/*/bin 필요)");

        cluster = PostgresTestCluster.start(binDir.get());
        cluster.applySchema(schemaFile());

        jdbc = new JdbcTemplate(cluster.dataSource());
        // users.id 는 GENERATED ALWAYS — 명시 값을 넣으려면 OVERRIDING SYSTEM VALUE 가 필요하다.
        jdbc.update("INSERT INTO users (id, email, password_hash) OVERRIDING SYSTEM VALUE VALUES (?, ?, ?)",
                OWNER_ID, OWNER_EMAIL, "test-only");

        ledger = new PostgresCardStatementLedger(jdbc, OWNER_EMAIL);
    }

    @AfterAll
    static void stopCluster() {
        if (cluster != null) {
            cluster.close();
            cluster = null;
        }
    }

    @BeforeEach
    void clearStatements() {
        // 테스트 간 격리 — 사용자 행은 @BeforeAll 에서 만든 것을 유지한다.
        jdbc.update("TRUNCATE TABLE card_statements RESTART IDENTITY");
    }

    private static Path schemaFile() {
        for (Path candidate : List.of(Path.of("db/schema.sql"), Path.of("apps/backend/db/schema.sql"))) {
            Path absolute = candidate.toAbsolutePath().normalize();
            if (Files.isRegularFile(absolute)) {
                return absolute;
            }
        }
        throw new IllegalStateException("db/schema.sql 을 찾지 못했습니다 (작업 디렉터리: "
                + Path.of("").toAbsolutePath() + ")");
    }

    private static CardStatementLedger.StatementRow statement(String kind, long total) {
        return statement(kind, START, END, total);
    }

    private static CardStatementLedger.StatementRow statement(String kind, String start, String end,
                                                              long total) {
        return new CardStatementLedger.StatementRow(0, COMPANY, kind, start.substring(0, 7),
                start, end, total);
    }

    // ------------------------------------------------------------------
    // mn-1: 실제 PostgreSQL 에서 가드가 동작하는지 5경우
    // ------------------------------------------------------------------

    @Test
    void rowCountIsPersistedAndNullDoesNotEraseIt() {
        ledger.upsert(new CardStatementLedger.StatementRow(0, COMPANY, "billing",
                START.substring(0, 7), START, END, 500_000, 42));
        assertThat(ledger.inRange("2026-12", "2026-12").get(0).rowCount()).isEqualTo(42);

        // row_count 를 모르는 저장은 SQL 의 COALESCE 로 기존 수를 유지한다.
        ledger.upsert(new CardStatementLedger.StatementRow(0, COMPANY, "billing",
                START.substring(0, 7), START, END, 510_000));
        assertThat(ledger.inRange("2026-12", "2026-12").get(0).rowCount()).isEqualTo(42);
        assertThat(ledger.inRange("2026-12", "2026-12").get(0).totalAmount()).isEqualTo(510_000);
    }

    @Test
    void billingSurvivesDetailForSamePeriod() {
        ch.qos.logback.classic.Logger logger = (ch.qos.logback.classic.Logger)
                org.slf4j.LoggerFactory.getLogger(PostgresCardStatementLedger.class);
        ch.qos.logback.core.read.ListAppender<ch.qos.logback.classic.spi.ILoggingEvent> appender =
                new ch.qos.logback.core.read.ListAppender<>();
        appender.start();
        logger.addAppender(appender);
        try {
            ledger.upsert(statement("billing", 500_000));
            ledger.upsert(statement("detail", 480_000));
        } finally {
            logger.detachAppender(appender);
        }

        List<CardStatementLedger.StatementRow> stored = ledger.inRange("2026-12", "2026-12");
        assertThat(stored).hasSize(1);
        assertThat(stored.get(0).kind()).isEqualTo("billing");
        assertThat(stored.get(0).totalAmount()).isEqualTo(500_000);

        // mn-2: 가드에 걸려 거부된 저장은 운영 로그에 카드사·기간과 함께 남는다.
        assertThat(appender.list.stream()
                .map(ch.qos.logback.classic.spi.ILoggingEvent::getFormattedMessage))
                .anyMatch(message -> message.contains("card statement skipped")
                        && message.contains("company=" + COMPANY)
                        && message.contains(START + "~" + END));
    }

    @Test
    void billingWinsRegardlessOfOrder() {
        ledger.upsert(statement("detail", 480_000));
        ledger.upsert(statement("billing", 500_000));

        List<CardStatementLedger.StatementRow> stored = ledger.inRange("2026-12", "2026-12");
        assertThat(stored).hasSize(1);
        assertThat(stored.get(0).kind()).isEqualTo("billing");
        assertThat(stored.get(0).totalAmount()).isEqualTo(500_000);
    }

    @Test
    void billingIsUpdatedByNewerBilling() {
        ledger.upsert(statement("billing", 500_000));
        ledger.upsert(statement("billing", 510_000));

        List<CardStatementLedger.StatementRow> stored = ledger.inRange("2026-12", "2026-12");
        assertThat(stored).hasSize(1);
        assertThat(stored.get(0).kind()).isEqualTo("billing");
        assertThat(stored.get(0).totalAmount()).isEqualTo(510_000);
    }

    @Test
    void detailIsUpdatedByNewerDetail() {
        ledger.upsert(statement("detail", 470_000));
        ledger.upsert(statement("detail", 480_000));

        List<CardStatementLedger.StatementRow> stored = ledger.inRange("2026-12", "2026-12");
        assertThat(stored).hasSize(1);
        assertThat(stored.get(0).kind()).isEqualTo("detail");
        assertThat(stored.get(0).totalAmount()).isEqualTo(480_000);
    }

    @Test
    void differentPeriodsKeepBothRows() {
        ledger.upsert(statement("billing", START, END, 500_000));
        ledger.upsert(statement("detail", "2026-12-10", "2026-12-20", 480_000));

        List<CardStatementLedger.StatementRow> stored = ledger.inRange("2026-12", "2026-12");
        assertThat(stored).hasSize(2);
        assertThat(stored).extracting(CardStatementLedger.StatementRow::kind)
                .containsExactlyInAnyOrder("billing", "detail");
        assertThat(stored).extracting(CardStatementLedger.StatementRow::totalAmount)
                .containsExactlyInAnyOrder(500_000L, 480_000L);
    }

    // ------------------------------------------------------------------
    // SQL 텍스트 고정 — 실 DB 가드가 위 테스트로 검증되므로 보조 가드다.
    // ------------------------------------------------------------------

    @Test
    void upsertSqlGuardsBillingFromDetailOverwrite() {
        assertThat(PostgresCardStatementLedger.UPSERT_SQL)
                .contains("ON CONFLICT (user_id, card_company, period_start, period_end) DO UPDATE SET")
                .contains("WHERE card_statements.kind <> 'billing' OR EXCLUDED.kind = 'billing'");
    }

    @Test
    void upsertSqlStillUpdatesAmountAndTimestamp() {
        assertThat(PostgresCardStatementLedger.UPSERT_SQL)
                .contains("kind = EXCLUDED.kind")
                .contains("usage_month = EXCLUDED.usage_month")
                .contains("total_amount = EXCLUDED.total_amount")
                .contains("updated_at = now()");
    }
}
