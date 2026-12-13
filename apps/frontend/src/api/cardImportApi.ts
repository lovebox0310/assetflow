import { apiFetch } from "./client";

/** §41 — 확정 반영 요청의 행. 파서 산출물에서 필요 필드만 옮긴다. */
export interface CardImportRow {
  rowKey: string;
  approvedAt: string;
  merchantName: string;
  supplyExVat: number;
  vat: number;
  grossAmount: number;
  cardMasked?: string;
  expenseKind?: string;
  subCategory?: string;
  businessNo?: string;
  businessCategory?: string;
  /** 카드 소유 구분. 명시되지 않으면 백엔드가 "본인"으로 저장한다. */
  memberRelation?: string;
  /** 카드사(삼성카드/현대카드). 카드번호만으로는 판별이 불확실해 업로드 시 판별값을 저장한다. */
  cardCompany?: string;
}

export interface MerchantRule {
  category: string;
  subCategory: string;
}

export interface CardImportResult {
  stored: number;
  received: number;
  totalRows: number;
  duplicatesInBatch: number;
  knownRowKeys: number;
  totals: { gross: number; vat: number; supplyExVat: number };
  supplyInconsistentRows: number;
  /**
   * §105·§113 CARD-MERGE-2: 이번 업로드 기간에서 정리한 이메일/미상 잔재 행 수.
   * 구서버나 정리 대상이 없으면 없거나 0 이다.
   */
  reconciled?: number;
  /**
   * §113: 기간이 겹쳐 자동 정리를 건너뛴 **카드사 그룹 수**(부분 업로드 판정).
   * 0 보다 크면 화면이 경고로 알린다 — 정리를 못 했다는 사실을 숨기지 않는다.
   */
  reconcileSkipped?: number;
}

/** 미리보기에서 이미 임포트된 행을 걸러 보여 주기 위한 키 목록. */
export function getImportedRowKeys(): Promise<string[]> {
  return apiFetch<string[]>("/api/v1/assets/card-imports/row-keys");
}

/**
 * §49, §55.10, §67: 저장된 가맹점 분류 규칙을 조회한다.
 * merchant 가 없으면 전체 규칙, 있으면 해당 가맹점만 — 자동 분류 제안을 포함한다.
 * §55.8.9: 가맹점별 업종(businessCategories)을 함께 보내면 키워드로 못 맞춘 가맹점을
 * 서버가 업종으로 제안한다. §67: 사업자번호(businessNos)는 키워드보다 먼저 쓰인다.
 * 업종·사업자번호를 모르면 해당 인자를 생략한다.
 * GET 쿼리스트링으로 긴 목록을 본낼 때 URL 길이/특수문자 제한으로 400 이 발생할 수 있어 POST 를 쓴다.
 */
export function getMerchantRules(
  merchants?: string[],
  businessCategories?: Record<string, string>,
  businessNos?: Record<string, string>,
): Promise<Record<string, MerchantRule>> {
  return apiFetch<Record<string, MerchantRule>>("/api/v1/assets/card-imports/merchant-rules", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({
      merchants: merchants ?? [],
      ...(businessCategories ? { businessCategories } : {}),
      ...(businessNos ? { businessNos } : {}),
    }),
  });
}

/** §29.2: 확정 시 서버가 재검증하고 저장한다. 요청에는 합계를 싣지 않는다(§29.7). */
export function submitCardImports(
  rows: CardImportRow[],
  merchantRules: Record<string, MerchantRule>,
): Promise<CardImportResult> {
  return apiFetch<CardImportResult>("/api/v1/assets/card-imports", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ rows, merchantRules }),
  });
}

export interface ReclassifyResult {
  total: number;
  updated: number;
  /** §66: legacy 'unclassified' 규칙을 복구한 건수(서버가 안 내려주면 0). */
  rulesRepaired?: number;
}

/** §55.8: 저장된 기존 카드 내역을 가맹점 규칙·키워드로 일괄 재분류한다. */
export function reclassifyCardImports(): Promise<ReclassifyResult> {
  return apiFetch<ReclassifyResult>("/api/v1/assets/card-imports/reclassify", {
    method: "POST",
  });
}

export interface CategoryUpdateResult {
  rowKey: string;
  merchantName: string;
  category: string;
  subCategory: string;
  updatedRows: number;
}

export interface UnclassifiedGroup {
  merchantName: string;
  count: number;
  grossTotal: number;
  firstApprovedAt: string;
  lastApprovedAt: string;
  businessCategory?: string;
  businessNo?: string;
}

export interface MerchantCategoryResult {
  merchantName: string;
  category: string;
  subCategory: string;
  updatedRows: number;
}

/** §55.8 미분류 작업함 — 가맹점 단위 묶음. 금액 큰 순으로 날라온다. */
export function listUnclassifiedGroups(): Promise<UnclassifiedGroup[]> {
  return apiFetch<UnclassifiedGroup[]>("/api/v1/assets/card-imports/unclassified");
}

/**
 * §55.10: 가맹점 하나의 모든 카드 행을 대분류·세부 분류로 바꾼다.
 * category 를 빈 문자열로 별낮면 미분류로 되돌리고 저장된 규칙도 지운다(되돌리기).
 */
export function assignMerchantCategory(
  merchantName: string,
  category: string,
  subCategory: string,
): Promise<MerchantCategoryResult> {
  return apiFetch<MerchantCategoryResult>("/api/v1/assets/card-imports/merchant-category", {
    method: "PATCH",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ merchantName, category, subCategory }),
  });
}

/**
 * §55.10: 한 카드 행의 대분류·세부 분류를 직접 바꾼다.
 * 같은 가맹점 행 전체와 향후 임포트 규칙(merchant_rules)에 함께 반영된다.
 */
export function updateCardImportCategory(
  rowKey: string,
  category: string,
  subCategory: string,
): Promise<CategoryUpdateResult> {
  return apiFetch<CategoryUpdateResult>("/api/v1/assets/card-imports/category", {
    method: "PATCH",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ rowKey, category, subCategory }),
  });
}

/** 월별 대분류 지출 합계 — 대시보드 지출 추이 차트용. */
export interface MonthlyCategoryTotal {
  /** YYYY-MM */
  month: string;
  /** 대분류 또는 "미분류" */
  category: string;
  gross: number;
}

/** 카드사·소유 구분별 월별 집계 — 대시보드 차트용. */
export interface CardCompanyGroup {
  /** YYYY-MM */
  month: string;
  cardCompany: string;
  memberRelation: string;
  count: number;
  grossAmount: number;
}

export function listCardCompanyGroups(from: string, to: string): Promise<CardCompanyGroup[]> {
  const query = new URLSearchParams({ from, to }).toString();
  return apiFetch<CardCompanyGroup[]>(`/api/v1/assets/card-imports/by-card?${query}`);
}

/**
 * §136 후속 — 대시보드 "카드별 본인·가족" 차트용 월 범위.
 * `by-card`(달력 월 승인일 합계)와 달리 **명세서 이용기간** 기준이라 카드내역 화면과 숫자가 맞는다.
 * 명세서가 있는 카드사는 청구액을 기간 내 거래 비율로 본인/가족에 배분한 값이다.
 */
export function listCardUsageMonthly(from: string, to: string): Promise<CardCompanyGroup[]> {
  const query = new URLSearchParams({ from, to }).toString();
  return apiFetch<CardCompanyGroup[]>(`/api/v1/assets/card-usage/monthly?${query}`);
}

/** §72 카드 명세서 요약 — 월별 금액을 명세서 이용기간 총액으로 표시한다. */
export interface CardStatement {
  id: number;
  cardCompany: string;
  /** billing: 정기 청구서(월 금액 기준), detail: 기간 지정 상세내역서 */
  kind: "billing" | "detail";
  /** 이용기간 시작 월 YYYY-MM */
  usageMonth: string;
  periodStart: string;
  periodEnd: string;
  totalAmount: number;
}

export function listCardStatements(from: string, to: string): Promise<CardStatement[]> {
  const query = new URLSearchParams({ from, to }).toString();
  return apiFetch<CardStatement[]>(`/api/v1/assets/card-imports/statements?${query}`);
}

/**
 * §136 B안 — 서버가 명세서와 거래 행을 한 번에 합쳐 내려 주는 월별 카드 사용 요약.
 * 기간·명세서 매칭과 합산은 서버가 한다. 프론트는 받은 값만 그린다.
 */
/** 카드사·출처별 수집 범위 — "수집 N건 · M.DD까지 · 출처"의 근거. */
export interface CardUsageCoverageSource {
  source: string;
  count: number;
  from: string | null;
  to: string | null;
  lastIngestedAt: string | null;
}

/** 카드사 수집 범위. 구 응답(필드 추가 전)에는 없을 수 있다. */
export interface CardUsageCoverage {
  rowCount: number;
  from: string | null;
  to: string | null;
  lastIngestedAt: string | null;
  /** 명세서 이용기간 끝보다 수집이 유예(3일) 초과로 짧으면 true */
  partial: boolean;
  sources: CardUsageCoverageSource[];
}

export interface CardUsageStatement {
  id: number;
  kind: "billing" | "detail";
  usageMonth: string;
  periodStart: string;
  periodEnd: string;
  totalAmount: number;
}

export interface CardUsageCompany {
  cardCompany: string;
  /** statement: 청구액 근거, approval: 승인일 합계 근거 */
  source: "statement" | "approval";
  /** 기존 "금액" — 명세서가 있으면 청구액, 없으면 승인일 합계 */
  amount: number;
  /** 선택한 달(달력 월)의 승인일 기준 사용액 — 화면 대표 행 값 */
  approvalAmount: number;
  /** 수집 범위 — 구 응답에는 없을 수 있다. */
  coverage?: CardUsageCoverage | null;
  statement: CardUsageStatement | null;
  reflectedCount: number;
  reflectedGross: number;
  /** 청구액 − 같은 기간 거래 합계. 명세서가 없으면 null */
  pending: number | null;
  lastApprovedAt: string | null;
  /** 이 달 명세서가 없을 때 참고용 최근 명세서 */
  recentStatement: CardUsageStatement | null;
}

export interface CardUsage {
  month: string;
  totals: {
    /** 카드사 금액의 합(명세서가 있으면 청구액) — 기존 호환 필드 */
    amount: number;
    /** 승인일 합계의 합 — 화면 상단 대표 숫자 */
    approvalTotal: number;
    billingTotal: number;
    reflectedTotal: number;
    pendingTotal: number;
    source: "statement" | "mixed" | "approval";
  };
  companies: CardUsageCompany[];
}

export function getCardUsage(month: string): Promise<CardUsage> {
  return apiFetch<CardUsage>(`/api/v1/assets/card-usage?month=${month}`);
}

/**
 * from~to(YYYY-MM, 양끝 포함)의 월별 대분류 합계를 조회한다.
 * 서버가 자산 이동(저축/투자)을 제외하고, 36개월을 넘는 범위는 400 으로 거절한다.
 *
 * source="card" 는 카드내역만 돌려준다 — §59 비상금 유지 개월의 변동지출 평균은
 * 고정/정기 항목과 이중계상하지 않도록 카드 소비만 본다. 기본값 "all" 은 기존과
 * 같이 카드 + 고정/정기 항목을 합친다.
 */
export function listMonthlyCategoryTotals(
  from: string,
  to: string,
  options?: { source?: "all" | "card" },
): Promise<MonthlyCategoryTotal[]> {
  const params: Record<string, string> = { from, to };
  if (options?.source) params.source = options.source;
  const query = new URLSearchParams(params).toString();
  return apiFetch<MonthlyCategoryTotal[]>(`/api/v1/assets/card-imports/monthly-categories?${query}`);
}
