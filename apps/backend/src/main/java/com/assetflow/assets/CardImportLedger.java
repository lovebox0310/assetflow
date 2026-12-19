package com.assetflow.assets;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

/**
 * 카드매입 원장 계약 — 임포트 확정 행의 저장처. §29.2: FE 미리보기는 참고고,
 * 이 원장에 들어가는 값은 서버가 재검증해 확정한다. §29.7: 합계는 저장하지 않는다 —
 * 행에서 재계산해 돌려준다. (지출 도메인이 이 데이터를 소비한다 — 스프린트 3 화면 창구)
 */
public interface CardImportLedger {

    /** §55.10: expenseKind = 대분류, subCategory = 세부 분류. */
    record ImportedRow(String rowKey, String approvedAt, String merchantName,
                       long supplyExVat, long vat, long grossAmount,
                       String cardMasked, String expenseKind, String subCategory,
                       String businessNo, String businessCategory,
                       String memberRelation, String cardCompany,
                       String source) {

        /** 출처를 모르는 기존 호출부(테스트·도구)는 업로드 정본(csv)으로 본다. */
        public ImportedRow(String rowKey, String approvedAt, String merchantName,
                           long supplyExVat, long vat, long grossAmount,
                           String cardMasked, String expenseKind, String subCategory,
                           String businessNo, String businessCategory,
                           String memberRelation, String cardCompany) {
            this(rowKey, approvedAt, merchantName, supplyExVat, vat, grossAmount,
                    cardMasked, expenseKind, subCategory, businessNo, businessCategory,
                    memberRelation, cardCompany, SOURCE_CSV);
        }
    }

    /** CSV/XLSX 수동 업로드 — 정본(canonical) 출처. */
    String SOURCE_CSV = "csv";
    /** 이메일 명세서 자동 수집. */
    String SOURCE_EMAIL = "email";
    /** 출처를 모르는 기존 행(백필 기본값). */
    String SOURCE_UNKNOWN = "unknown";

    /** null/공백은 csv 로 본다. 대소문자는 소문자로 맞춘다. */
    static String normalizeSource(String source) {
        if (source == null || source.isBlank()) {
            return SOURCE_CSV;
        }
        return source.trim().toLowerCase(Locale.ROOT);
    }

    /** 미분류 작업함의 가맹점 묶음 (§55.8). */
    record UnclassifiedGroup(String merchantName, int count, long grossTotal,
                             String firstApprovedAt, String lastApprovedAt,
                             String businessCategory, String businessNo) {}

    /**
     * 월별 대분류 지출 합계 — 대시보드 추이 차트용.
     * 자산 이동(저축/투자)은 지출이 아니므로 제외한다(§55.10.3).
     * 미분류는 category = "미분류" 로 묶는다.
     */
    record MonthlyCategoryTotal(String month, String category, long gross) {}

    List<ImportedRow> all();

    /** 승인일이 해당 월(YYYY-MM)인 행 — 지출 화면의 "가져온 카드내역" 표용 (§42). */
    List<ImportedRow> inMonth(String month);

    /**
     * 승인일이 {@code fromDate}~{@code toDate}(YYYY-MM-DD, 양끝 포함)인 행.
     * §136 B안: 명세서 이용기간(달을 넘김) 안의 거래를 한 번에 읽어 서버에서 합산한다.
     */
    List<ImportedRow> inRange(String fromDate, String toDate);

    /** 사업자번호가 같은 행 — 사용자 사업자번호 규칙의 공유 여부 판단용 (§67). */
    List<ImportedRow> byBusinessNo(String businessNo);

    /** 가맹점명의 대표 사업자번호. 없으면 null. */
    String businessNoForMerchant(String merchantName);

    Set<String> existingRowKeys();

    /** 카드사·출처별 수집 범위. lastIngestedAt 은 마지막 적재 시각(ISO-8601, 모르면 null). */
    record SourceCoverage(String source, int count, String from, String to, String lastIngestedAt) {}

    /** 카드사별 수집 범위 — 화면의 "수집 N건 · M.DD까지 · 출처"가 쓰는 값. */
    record Coverage(String cardCompany, int rowCount, String from, String to,
                    String lastIngestedAt, List<SourceCoverage> sources) {}

    /** 카드사·출처별 집계 1회(GROUP BY card_company, source) — 카드사 순서는 첫 등장 순. */
    List<Coverage> coverage();

    /** 이미 있는 rowKey 는 건너뛴다(§29.6 중복 반영 금지). 새로 저장된 건수를 돌려준다. */
    int addAll(List<ImportedRow> incoming);

    /**
     * §71·CARD-MERGE-1 출처가 달라도 같은 거래로 볼 수 있는 자연키.
     *
     * <p>수동 업로드(CSV/XLSX)와 이메일 명세서는 `row_key` 형식이 다르고, 같은
     * 가맹점이라도 공백·괄호 표기가 다르다(예: {@code (주)합성마트 - 합성지점} vs
     * {@code 합성마트 합성지점}). 그래서 저장 전에 <b>카드사·이용일·금액</b>으로
     * 중복을 판정한다. 가맹점명은 키에 넣지 않는다 — 표기가 달라 같은 거래가
     * 중복 저장되던 원인이다. 같은 날 같은 금액의 서로 다른 가맹점은 배치 순번
     * ({@code #1}, {@code #2})으로 구분해 둘 다 보존한다.</p>
     */
    static String naturalKey(String cardCompany, String approvedAt, long grossAmount) {
        return (cardCompany == null ? "" : cardCompany) + "|" + approvedAt + "|" + grossAmount;
    }

    /** rowKey 로 한 행을 찾는다 — 카테고리 수정 API 용 (§55.8). */
    Optional<ImportedRow> find(String rowKey);

    /** 기존 행의 대분류·세부를 변경한다 (§55.8 일괄 재분류). 변경된 행이 있으면 true. */
    boolean updateClassification(String rowKey, String category, String subCategory);

    /** 같은 가맹점의 모든 행을 한 분류로 바꾼다 (§55.8 사용자 수정). 변경 건수를 돌려준다. */
    int updateClassificationByMerchant(String merchantName, String category, String subCategory);

    /** 미분류 행을 가맹점 단위로 묶어 금액 큰 순으로 돌려준다 (§55.8 작업함). */
    List<UnclassifiedGroup> unclassifiedGroups();

    /** 같은 가맹점의 모든 행을 미분류로 되돌린다 (§55.8 되돌리기). 변경 건수를 돌려준다. */
    int clearClassificationByMerchant(String merchantName);

    /**
     * fromMonth~toMonth(YYYY-MM, 양끝 포함)의 월별 대분류 지출 합계.
     * 자산 이동(저축/투자) 행은 뺀다 — 지출 추이 차트가 소비만 보여주도록.
     */
    List<MonthlyCategoryTotal> monthlyCategoryTotals(String fromMonth, String toMonth);

    /**
     * 동일한 masked 카드번호를 가진 행 중 card_company 가 이미 채워진 행을 참고해
     * 비어 있는 card_company 를 채운다. 안전한 추론이 가능한 행만 갱신한다.
     */
    int backfillCardCompany();

    /**
     * CARD-MERGE-2: CSV 가 덮는 기간의 이메일/미상 잔재를 정리한다.
     *
     * <p>이메일 명세서와 CSV 는 금액 표기가 다르다(이메일은 부가세 0, 승인번호 없음).
     * 그래서 같은 거래인데도 (카드사·이용일·금액) 자연키가 어긋나 병합되지 못하고
     * 이메일 행이 잔재로 남는다. CSV 가 그 기간을 덮었다면 그 기간의 정본은 CSV 이므로,
     * <b>같은 카드사</b>의 {@code source IN ('unknown','email')} 행 중
     * {@code approvedAt} 이 {@code fromDate}~{@code toDate}(양끝 포함) 인 행을 지운다.</p>
     *
     * <p>{@code source='csv'} 행은 이 메서드로 절대 지워지지 않는다. 카드사 비교는
     * null 과 빈 문자열을 같이 본다(COALESCE). 지운 건수를 돌려준다.</p>
     */
    int deleteUnconfirmedInRange(String cardCompany, String fromDate, String toDate);
}
