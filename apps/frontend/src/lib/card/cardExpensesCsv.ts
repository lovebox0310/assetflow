import type { CardImportRowFull } from "../../api/expensesApi";
import { isUnclassified } from "../../data/expenseCategories";

/** §55.10 CSV 내보내기 [날짜 | 사용처(가맹점) | 금액 | 카테고리 | 세부 분류]. */
export const CARD_EXPENSES_CSV_HEADER = "날짜,사용처(가맹점),금액,카테고리,세부 분류";

/**
 * 월 카드내역을 CSV 문자열로 만든다.
 *
 * BOM 은 **헤더 문자열 앞**에 붙인다. BOM 을 배열의 별도 원소로 두고 `\n` 으로
 * 이으면 첫 줄이 BOM 만 있는 빈 줄이 되고, Excel 은 1행을 빈 줄로, pandas 는
 * 컬럼명에 BOM 문자를 넣어 읽는다.
 */
export function buildCardExpensesCsv(rows: readonly CardImportRowFull[]): string {
  const lines = rows.map((r) => {
    const category = r.expenseKind?.trim() || "미분류";
    const sub = isUnclassified(category) ? "" : (r.subCategory?.trim() || "");
    return [
      r.approvedAt,
      `"${r.merchantName.replace(/"/g, '""')}"`,
      String(r.grossAmount),
      `"${category}"`,
      `"${sub}"`,
    ].join(",");
  });
  return ["﻿" + CARD_EXPENSES_CSV_HEADER, ...lines].join("\n");
}
