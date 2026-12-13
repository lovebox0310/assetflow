import { describe, expect, it } from "vitest";
import { buildCardExpensesCsv, CARD_EXPENSES_CSV_HEADER } from "./cardExpensesCsv";
import type { CardImportRowFull } from "../../api/expensesApi";

function row(overrides: Partial<CardImportRowFull> = {}): CardImportRowFull {
  return {
    rowKey: "r1",
    approvedAt: "2026-10-01",
    merchantName: "우아한형제들",
    supplyExVat: 1_000,
    vat: 100,
    grossAmount: 1_100,
    ...overrides,
  };
}

describe("buildCardExpensesCsv", () => {
  it("첫 줄이 BOM + 헤더다 — BOM 만 있는 빈 줄이 없다", () => {
    const csv = buildCardExpensesCsv([row()]);
    const firstLine = csv.split("\n")[0]!;
    expect(firstLine).toBe("﻿" + CARD_EXPENSES_CSV_HEADER);
    expect(firstLine.replace(/^﻿/, "")).toBe(CARD_EXPENSES_CSV_HEADER);
    // 첫 줄이 BOM 하나뿐이면 Excel·pandas 가 헤더를 2행으로 읽는다.
    expect(firstLine.length).toBeGreaterThan(1);
  });

  it("가맹점 이름의 따옴표를 CSV 규칙대로 이스케이프한다", () => {
    const csv = buildCardExpensesCsv([row({ merchantName: '김밥"천국"' })]);
    expect(csv).toContain('"김밥""천국"""');
  });

  it("카테고리가 없거나 미분류면 '미분류'로 쓰고 세부 분류를 비운다", () => {
    const csv = buildCardExpensesCsv([
      row({ expenseKind: "" }),
      row({ rowKey: "r2", expenseKind: "unclassified", subCategory: "무시됨" }),
    ]);
    const lines = csv.split("\n");
    expect(lines[1]!.endsWith('"미분류",""')).toBe(true);
    expect(lines[2]!.endsWith('"unclassified",""')).toBe(true);
  });
});
