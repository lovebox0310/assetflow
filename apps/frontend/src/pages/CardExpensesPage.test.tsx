import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import { cleanup, fireEvent, render, screen, waitFor, within } from "@testing-library/react";
import { CardExpensesPage } from "./CardExpensesPage";
import { clearInflight } from "../api/client";
import { clearToken, saveToken } from "../auth/authStore";

/**
 * §58 — 지출 화면에서 분리한 카드내역 탭.
 * 카드 원장 렌더·카테고리 분류·미분류 작업함·필터가 이 화면에서 동작한다.
 */

type Handler = (path: string, init?: RequestInit) => Response | Promise<Response>;

function stubFetch(handler: Handler) {
  const fetchMock = vi.fn((input: RequestInfo | URL, init?: RequestInit) => {
    const path = String(input);
    // 카드내역 화면은 카드메일 설정을 1회 읽는다 — 미설정(404 NOT_FOUND)이 정상이라 고정 응답한다.
    if (path.includes("/card-email-import-settings")) return Promise.resolve(notFound());
    return Promise.resolve(handler(path, init));
  });
  vi.stubGlobal("fetch", fetchMock);
  return fetchMock;
}

function apiResponse(data: unknown, ok = true, status = 200): Response {
  const body = ok
    ? { code: "OK", message: "loaded", data }
    : { code: "INVALID_REQUEST", message: "Invalid request", details: "", timestamp: "" };
  return { ok, status, json: async () => body } as Response;
}

/** 카드 명세서 자동 수집 설정이 아직 없을 때의 응답(404 NOT_FOUND). */
function notFound(): Response {
  return {
    ok: false,
    status: 404,
    json: async () => ({ code: "NOT_FOUND", message: "not found", details: "", timestamp: "" }),
  } as Response;
}


/** §136 B안 응답의 카드사 행. */
interface UsageCompany {
  cardCompany: string;
  source: "statement" | "approval";
  amount: number;
  approvalAmount: number;
  statement: null | {
    id: number; kind: "billing" | "detail"; usageMonth: string;
    periodStart: string; periodEnd: string; totalAmount: number;
  };
  reflectedCount: number;
  reflectedGross: number;
  pending: number | null;
  lastApprovedAt: string | null;
  recentStatement: null | { id: number; kind: "billing" | "detail"; usageMonth: string; periodStart: string; periodEnd: string; totalAmount: number };
}

/** 카드사·명세서가 없는 달(승인일 기준). */
function emptyUsage(
  totals: Partial<{ amount: number; approvalTotal: number; billingTotal: number; reflectedTotal: number; pendingTotal: number; source: "statement" | "mixed" | "approval" }> = {},
  companies: UsageCompany[] = [],
) {
  return {
    month: "2026-10",
    totals: {
      amount: 0, approvalTotal: 0, billingTotal: 0, reflectedTotal: 0, pendingTotal: 0,
      source: "approval" as const, ...totals,
    },
    companies,
  };
}

/** 카드사 행에서 합계를 계산해 서버 응답을 만든다 — 화면은 이 값만 그린다. */
function usageWith(companies: UsageCompany[], month = "2026-10") {
  const billingTotal = companies.filter((c) => c.statement).reduce((acc, c) => acc + (c.statement?.totalAmount ?? 0), 0);
  const reflectedTotal = companies.filter((c) => c.statement).reduce((acc, c) => acc + c.reflectedGross, 0);
  const amount = companies.reduce((acc, c) => acc + c.amount, 0);
  const approvalTotal = companies.reduce((acc, c) => acc + c.approvalAmount, 0);
  const withStatement = companies.filter((c) => c.statement).length;
  const source = withStatement === 0 ? "approval" : withStatement === companies.length ? "statement" : "mixed";
  return {
    month,
    totals: {
      amount, approvalTotal, billingTotal, reflectedTotal,
      pendingTotal: billingTotal - reflectedTotal, source,
    } as { amount: number; approvalTotal: number; billingTotal: number; reflectedTotal: number; pendingTotal: number; source: "statement" | "mixed" | "approval" },
    companies,
  };
}

function statementCompany(
  cardCompany: string,
  totalAmount: number,
  opts: { start?: string; end?: string; reflected?: number; count?: number; approval?: number } = {},
): UsageCompany {
  const reflected = opts.reflected ?? 0;
  return {
    cardCompany, source: "statement", amount: totalAmount,
    approvalAmount: opts.approval ?? totalAmount,
    statement: {
      id: 1, kind: "billing", usageMonth: "2026-10",
      periodStart: opts.start ?? "2026-10-02", periodEnd: opts.end ?? "2026-11-03",
      totalAmount,
    },
    reflectedCount: opts.count ?? 0, reflectedGross: reflected,
    pending: totalAmount - reflected, lastApprovedAt: null, recentStatement: null,
  };
}

function approvalCompany(cardCompany: string, amount: number, lastApprovedAt: string | null = null): UsageCompany {
  return {
    cardCompany, source: "approval", amount, approvalAmount: amount, statement: null,
    reflectedCount: 0, reflectedGross: 0, pending: null, lastApprovedAt, recentStatement: null,
  };
}

/**
 * 미분류 작업함만 채운 응답 — #46 검색 버튼 테스트 공용.
 * 카드 원장·명세서는 빈 배열로 둬 분류 편집 버튼이 작업함에만 생기게 한다.
 */
function unclassifiedStub(groups: unknown[]) {
  return (path: string) => {
    if (path.includes("/card-imports/row-keys")) return apiResponse([]);
    if (path.includes("/assets/card-imports/unclassified")) return apiResponse(groups);
    if (path.includes("/assets/card-usage")) return apiResponse(emptyUsage());
    if (path.includes("/assets/card-imports")) return apiResponse([]);
    return apiResponse({}, false, 500);
  };
}

function renderPage(overrides: Partial<Parameters<typeof CardExpensesPage>[0]> = {}) {
  return render(
    <CardExpensesPage
      month="2026-10"
      onMonthChange={() => {}}
      onOpenDashboard={() => {}}
      onOpenAssets={() => {}}
      onOpenExpenses={() => {}}
      onOpenSettings={() => {}}
      {...overrides}
    />,
  );
}

describe("CardExpensesPage (§58 카드내역 탭)", () => {
  afterEach(() => {
    cleanup();
    vi.unstubAllGlobals();
    clearInflight();
  });

  beforeEach(() => {
    clearToken();
    saveToken("tok", Date.now() + 60_000);
  });

  it("가져온 카드내역을 카드 원장에서 렌더한다 (§41)", async () => {
    stubFetch((path) => {
      if (path.includes("/card-imports/row-keys")) return apiResponse([]);
      if (path.includes("/assets/card-imports/unclassified")) return apiResponse([]);
      if (path.includes("/assets/card-usage")) return apiResponse(emptyUsage());
      if (path.includes("/assets/card-imports")) return apiResponse([
        { rowKey: "k1", approvedAt: "2026-10-01", merchantName: "우아한형제들", supplyExVat: 37_273, vat: 3_727, grossAmount: 41_000 },
        { rowKey: "k2", approvedAt: "2026-10-02", merchantName: "GS25", supplyExVat: 2_909, vat: 291, grossAmount: 3_200 },
      ]);
      return apiResponse({}, false, 500);
    });
    renderPage();

    expect(await screen.findByText("우아한형제들")).toBeDefined();
    expect(screen.getByText("GS25")).toBeDefined();
    // 합계(행 재계산): 41,000 + 3,200 = 44,200원
    expect(screen.getAllByText("44,200원").length).toBeGreaterThan(0);
  });

  it("카드사별 표는 서버가 합친 청구액·거래 반영·미수집을 그대로 보여 준다 (§136 B안)", async () => {
    stubFetch((path) => {
      if (path.includes("/card-imports/row-keys")) return apiResponse([]);
      if (path.includes("/assets/card-imports/unclassified")) return apiResponse([]);
      if (path.includes("/assets/card-usage")) return apiResponse({
        month: "2026-10",
        totals: {
          amount: 3_688_873, approvalTotal: 3_826_403, billingTotal: 3_326_643,
          reflectedTotal: 3_464_173, pendingTotal: -137_530, source: "mixed",
        },
        companies: [
          {
            cardCompany: "현대카드", source: "statement", amount: 3_326_643,
            approvalAmount: 3_464_173,
            statement: {
              id: 1, kind: "billing", usageMonth: "2026-10",
              periodStart: "2026-10-02", periodEnd: "2026-11-03", totalAmount: 3_326_643,
            },
            reflectedCount: 1, reflectedGross: 3_464_173, pending: -137_530,
            lastApprovedAt: "2026-10-31", recentStatement: null,
          },
          {
            cardCompany: "삼성카드", source: "approval", amount: 362_230,
            approvalAmount: 362_230,
            statement: null, reflectedCount: 0, reflectedGross: 0, pending: null,
            lastApprovedAt: "2026-10-21",
            recentStatement: {
              id: 2, kind: "billing", usageMonth: "2026-09",
              periodStart: "2026-09-03", periodEnd: "2026-10-02", totalAmount: 890_156,
            },
          },
        ],
      });
      if (path.includes("/assets/card-imports")) return apiResponse([
        {
          rowKey: "h1", approvedAt: "2026-10-31", merchantName: "현대가맹점",
          supplyExVat: 3_149_266, vat: 314_907, grossAmount: 3_464_173, cardCompany: "현대카드",
        },
        {
          rowKey: "s1", approvedAt: "2026-10-21", merchantName: "삼성가맹점",
          supplyExVat: 329_300, vat: 32_930, grossAmount: 362_230, cardCompany: "삼성카드",
        },
      ]);
      return apiResponse({}, false, 500);
    });
    renderPage();

    expect(await screen.findByRole("heading", { name: "카드사별 사용금액" })).toBeDefined();
    const table = await screen.findByRole("table", { name: /카드사별 사용액/ });
    // 사용액(승인일)과 청구 예정(명세서)을 각자의 열로 보여 준다.
    expect(within(table).getAllByText("3,464,173원").length).toBeGreaterThan(0);
    expect(within(table).getByText("3,326,643원")).toBeDefined();
    expect(within(table).getByText("10.02~11.03")).toBeDefined();
    // 리뷰 #1: 음수는 부호 대신 "초과"로 읽는다.
    expect(within(table).getByText("초과 137,530원")).toBeDefined();
    // 명세서가 없는 카드사는 청구 예정 "-" 이고 승인일 사용액만 있다.
    expect(within(table).getByText("362,230원")).toBeDefined();
    expect(within(table).getAllByText("승인일 기준").length).toBe(2);
    // 최근 명세서 기간은 대표 행의 기준과 섞이지 않게 더 이상 보여 주지 않는다.
    expect(screen.queryByText(/최근 2026-09-03/)).toBeNull();
    // 상단 대표 숫자 = 선택한 달의 승인일 합계.
    const hero = screen.getByRole("group", { name: "카드 사용 요약" });
    expect(within(hero).getByText("2026년 10월 카드 사용 (승인일 기준)")).toBeDefined();
    expect(within(hero).getByText("3,826,403원")).toBeDefined();
    expect(within(hero).getByText("청구 예정 3,326,643원 (10.02~11.03)")).toBeDefined();
  });

  /*
   * 이슈 #후속 — 대표 숫자는 승인일 기준이고, 청구액(명세서)은 보조 줄로만 내려간다.
   * 표의 사용액 열 합 = 대표 숫자임을 화면 값으로 고정한다(서버 합계 일치는 백엔드 테스트).
   */
  it("대표 숫자는 행의 승인일 사용액 합과 같고 청구액과 섞이지 않는다", async () => {
    stubFetch((path) => {
      if (path.includes("/card-imports/row-keys")) return apiResponse([]);
      if (path.includes("/assets/card-imports/unclassified")) return apiResponse([]);
      if (path.includes("/assets/card-usage")) return apiResponse({
        month: "2026-10",
        totals: {
          amount: 458_700, approvalTotal: 126_400, billingTotal: 412_300,
          reflectedTotal: 70_000, pendingTotal: 342_300, source: "mixed",
        },
        companies: [
          {
            cardCompany: "현대카드", source: "statement", amount: 412_300,
            approvalAmount: 80_000,
            statement: {
              id: 1, kind: "billing", usageMonth: "2026-10",
              periodStart: "2026-09-15", periodEnd: "2026-10-14", totalAmount: 412_300,
            },
            reflectedCount: 2, reflectedGross: 70_000, pending: 342_300,
            lastApprovedAt: "2026-10-14", recentStatement: null,
          },
          {
            cardCompany: "삼성카드", source: "approval", amount: 46_400,
            approvalAmount: 46_400, statement: null,
            reflectedCount: 0, reflectedGross: 0, pending: null,
            lastApprovedAt: "2026-10-06",
            recentStatement: {
              id: 2, kind: "detail", usageMonth: "2026-10",
              periodStart: "2026-09-01", periodEnd: "2026-09-30", totalAmount: 128_000,
            },
          },
        ],
      });
      if (path.includes("/assets/card-imports")) return apiResponse([]);
      return apiResponse({}, false, 500);
    });
    renderPage();

    const hero = await screen.findByRole("group", { name: "카드 사용 요약" });
    // 대표 = 80,000 + 46,400. 청구액 412,300 은 보조 줄로만 내려간다.
    expect(within(hero).getByText("126,400원")).toBeDefined();
    expect(within(hero).queryByText("458,700원")).toBeNull();
    expect(within(hero).getByText("청구 예정 412,300원 (09.15~10.14)")).toBeDefined();

    const table = screen.getByRole("table", { name: /카드사별 사용액/ });
    const rendered = ["80,000원", "46,400원"].map((text) => within(table).getByText(text));
    const sum = rendered.reduce((acc, el) => acc + Number((el.textContent ?? "").replace(/[^0-9]/g, "")), 0);
    const heroNumber = Number(
      (within(hero).getByText("126,400원").textContent ?? "").replace(/[^0-9]/g, ""),
    );
    expect(sum).toBe(heroNumber);
  });

  it("상단 합계는 서버가 합친 하나의 숫자다 — 추가 월 조회 없이 응답만 쓴다 (§136 B안)", async () => {
    const fetchMock = stubFetch((path) => {
      if (path.includes("/card-imports/row-keys")) return apiResponse([]);
      if (path.includes("/assets/card-imports/unclassified")) return apiResponse([]);
      if (path.includes("/assets/card-usage")) return apiResponse({
        month: "2026-10",
        totals: {
          amount: 500_000, approvalTotal: 420_000, billingTotal: 500_000,
          reflectedTotal: 330_000, pendingTotal: 170_000, source: "statement",
        },
        companies: [
          {
            cardCompany: "현대카드", source: "statement", amount: 300_000, approvalAmount: 220_000,
            statement: {
              id: 1, kind: "billing", usageMonth: "2026-10",
              periodStart: "2026-10-02", periodEnd: "2026-10-15", totalAmount: 300_000,
            },
            reflectedCount: 1, reflectedGross: 220_000, pending: 80_000,
            lastApprovedAt: "2026-10-05", recentStatement: null,
          },
          {
            cardCompany: "삼성카드", source: "statement", amount: 200_000, approvalAmount: 200_000,
            statement: {
              id: 2, kind: "billing", usageMonth: "2026-10",
              periodStart: "2026-10-02", periodEnd: "2026-10-15", totalAmount: 200_000,
            },
            reflectedCount: 1, reflectedGross: 110_000, pending: 90_000,
            lastApprovedAt: "2026-10-06", recentStatement: null,
          },
        ],
      });
      if (path.includes("/assets/card-imports")) return apiResponse([
        {
          rowKey: "h1", approvedAt: "2026-10-05", merchantName: "현대가맹점",
          supplyExVat: 200_000, vat: 20_000, grossAmount: 220_000, expenseKind: "식비", cardCompany: "현대카드",
        },
        {
          rowKey: "s1", approvedAt: "2026-10-06", merchantName: "삼성가맹점",
          supplyExVat: 100_000, vat: 10_000, grossAmount: 110_000, expenseKind: "식비", cardCompany: "삼성카드",
        },
      ]);
      return apiResponse({}, false, 500);
    });
    renderPage();

    const hero = await screen.findByRole("group", { name: "카드 사용 요약" });
    expect(within(hero).getByText("2026년 10월 카드 사용 (승인일 기준)")).toBeDefined();
    // 220,000 + 200,000 — 행의 승인일 사용액을 합친 하나의 숫자.
    expect(within(hero).getByText("420,000원")).toBeDefined();
    expect(within(hero).getByText("청구 예정 500,000원 (10.02~10.15)")).toBeDefined();
    expect(within(hero).getByText("거래 반영 330,000원 · 미수집 170,000원")).toBeDefined();

    // §136 B안: 프론트는 명세서·행을 따로 받아 합치지 않는다 — 카드 사용 API 1회면 끝난다.
    const urls = fetchMock.mock.calls.map(([input]) => String(input));
    expect(urls.filter((u) => u.includes("/assets/card-usage")).length).toBe(1);
    expect(urls.filter((u) => u.includes("/card-imports/statements")).length).toBe(0);
  });

  it("카드사 행에 수집 범위를 보여 주고, 기간을 못 덮으면 '일부 수집' 배지를 붙인다", async () => {
    const company = statementCompany("현대카드", 412_300, {
      reflected: 80_000, count: 2, start: "2026-10-02", end: "2026-10-20",
    });
    stubFetch((path) => {
      if (path.includes("/card-imports/row-keys")) return apiResponse([]);
      if (path.includes("/assets/card-imports/unclassified")) return apiResponse([]);
      if (path.includes("/assets/card-usage")) return apiResponse({
        ...usageWith([company]),
        companies: [{
          ...company,
          coverage: {
            rowCount: 2, from: "2026-10-10", to: "2026-10-16", lastIngestedAt: null,
            partial: true,
            sources: [{ source: "csv", count: 2, from: "2026-10-10", to: "2026-10-16", lastIngestedAt: null }],
          },
        }],
      });
      if (path.includes("/assets/card-imports")) return apiResponse([]);
      return apiResponse({}, false, 500);
    });
    renderPage();

    const table = await screen.findByRole("table", { name: /카드사별 사용액/ });
    // 데스크톱 열과 모바일 보조줄 모두 같은 문구를 쓴다.
    expect(within(table).getAllByText("수집 2건 · 10.16까지 · CSV").length).toBeGreaterThan(0);
    expect(screen.getByText("일부 수집")).toBeDefined();
    expect(screen.getByText("일부 수집").getAttribute("title"))
      .toBe("명세서 이용기간 끝보다 수집 범위가 3일 넘게 짧습니다");
  });

  it("구 응답(coverage 없음)에서는 기존 보조줄로 폴백하고 배지를 붙이지 않는다", async () => {
    stubFetch((path) => {
      if (path.includes("/card-imports/row-keys")) return apiResponse([]);
      if (path.includes("/assets/card-imports/unclassified")) return apiResponse([]);
      if (path.includes("/assets/card-usage")) return apiResponse(usageWith([
        statementCompany("현대카드", 100_000, { start: "2026-10-02", end: "2026-11-03" }),
      ]));
      if (path.includes("/assets/card-imports")) return apiResponse([]);
      return apiResponse({}, false, 500);
    });
    renderPage();

    const table = await screen.findByRole("table", { name: /카드사별 사용액/ });
    expect(within(table).getAllByText(/청구 100,000원 · 10.02~11.03/).length).toBeGreaterThan(0);
    expect(screen.queryByText("일부 수집")).toBeNull();
  });

  it("카드 명세서가 없으면 카드 금액 옆에 '추정' 배지를 붙인다 (이슈 #51)", async () => {
    stubFetch((path) => {
      if (path.includes("/card-imports/row-keys")) return apiResponse([]);
      if (path.includes("/assets/card-imports/unclassified")) return apiResponse([]);
      if (path.includes("/assets/card-usage")) return apiResponse(emptyUsage({ amount: 41_000, approvalTotal: 41_000 }, [
        {
          cardCompany: "미확인", source: "approval", amount: 41_000, approvalAmount: 41_000, statement: null,
          reflectedCount: 0, reflectedGross: 0, pending: null,
          lastApprovedAt: "2026-10-01", recentStatement: null,
        },
      ]));
      if (path.includes("/assets/card-imports")) return apiResponse([
        { rowKey: "k1", approvedAt: "2026-10-01", merchantName: "우아한형제들", supplyExVat: 37_273, vat: 3_727, grossAmount: 41_000, expenseKind: "식비", subCategory: "배달" },
      ]);
      return apiResponse({}, false, 500);
    });
    renderPage();

    const badge = await screen.findByText("추정");
    expect(badge.getAttribute("title")).toBe("카드 명세서가 없어 승인일 기준으로 계산했습니다");
    // 명세서가 없으면 청구액·거래 반영·미수집 행 자체가 없다.
    expect(screen.queryByText(/카드 청구액/)).toBeNull();
    expect(screen.queryByText(/기간 차이/)).toBeNull();
  });

  it("명세서 기준이면 '추정' 배지가 없다 (이슈 #51)", async () => {
    stubFetch((path) => {
      if (path.includes("/card-imports/row-keys")) return apiResponse([]);
      if (path.includes("/assets/card-imports/unclassified")) return apiResponse([]);
      if (path.includes("/assets/card-usage")) return apiResponse(usageWith([
        statementCompany("현대카드", 3_326_643, { reflected: 41_000, count: 1 }),
      ]));
      if (path.includes("/assets/card-imports")) return apiResponse([
        { rowKey: "k1", approvedAt: "2026-10-01", merchantName: "우아한형제들", supplyExVat: 37_273, vat: 3_727, grossAmount: 41_000, expenseKind: "식비", subCategory: "배달", cardCompany: "현대카드" },
      ]);
      return apiResponse({}, false, 500);
    });
    renderPage();

    // 명세서가 화면에 반영된 뒤(카드사별 표의 사용액·청구 예정) 배지가 없음을 확인한다.
    const table = await screen.findByRole("table", { name: /카드사별 사용액/ });
    expect((await within(table).findAllByText("3,326,643원")).length).toBeGreaterThan(0);
    expect(screen.queryByText("추정")).toBeNull();
  });

  /*
   * 이슈 #56 — 판단은 카드사별이다. 현대는 명세서가 없고 삼성만 있어 "일부 추정"이다.
   * §136 B안에서도 출처 판정은 서버가 MonthlyExpenseTotals 규칙으로 내려 준다.
   */
  it("일부 카드사만 명세서가 있으면 '일부 추정' 배지와 '일부' 라벨을 보여 준다 (이슈 #56)", async () => {
    stubFetch((path) => {
      if (path.includes("/card-imports/row-keys")) return apiResponse([]);
      if (path.includes("/assets/card-imports/unclassified")) return apiResponse([]);
      if (path.includes("/assets/card-usage")) return apiResponse({
        month: "2026-10",
        totals: {
          amount: 4_099_033, approvalTotal: 4_099_033, billingTotal: 890_156,
          reflectedTotal: 0, pendingTotal: 890_156, source: "mixed",
        },
        companies: [
          statementCompany("삼성카드", 890_156, { start: "2026-09-03", end: "2026-10-02" }),
          approvalCompany("현대카드", 3_208_877, "2026-10-15"),
        ],
      });
      if (path.includes("/assets/card-imports")) return apiResponse([
        {
          rowKey: "h1", approvedAt: "2026-10-15", merchantName: "현대가맹점",
          supplyExVat: 2_900_000, vat: 308_877, grossAmount: 3_208_877, expenseKind: "식비",
          cardCompany: "현대카드",
        },
        {
          rowKey: "s1", approvedAt: "2026-10-20", merchantName: "삼성가맹점",
          supplyExVat: 830_000, vat: 85_220, grossAmount: 915_220, expenseKind: "식비",
          cardCompany: "삼성카드",
        },
      ]);
      return apiResponse({}, false, 500);
    });
    renderPage();

    const summary = await screen.findByLabelText("이 달 카드 카테고리별 합계");
    const badge = await within(summary).findByText("일부 추정");
    expect(badge.getAttribute("title")).toBe("일부 카드사는 명세서가 없어 승인일 기준으로 계산했습니다");
    // 청구액 행은 명세서가 있는 카드사만의 합계다 — 라벨이 그 사실을 밝힌다.
    expect(within(summary).getByText("카드 청구액 (명세서, 일부)")).toBeDefined();
    expect(within(summary).getAllByText("890,156원").length).toBeGreaterThan(0);
    expect(within(summary).getByText("└ 거래 반영 (같은 기간, 일부)")).toBeDefined();
    expect(within(summary).getByText("└ 미수집 (일부)")).toBeDefined();
    // "일부 추정"만 있고 전체 추정("추정")은 아니다.
    expect(within(summary).queryByText("추정")).toBeNull();
  });

  it("전부 명세서면 '일부 추정' 배지와 '일부' 라벨이 없다 (이슈 #56)", async () => {
    stubFetch((path) => {
      if (path.includes("/card-imports/row-keys")) return apiResponse([]);
      if (path.includes("/assets/card-imports/unclassified")) return apiResponse([]);
      if (path.includes("/assets/card-usage")) return apiResponse(usageWith([
        statementCompany("현대카드", 3_326_643, { reflected: 41_000, count: 1 }),
      ]));
      if (path.includes("/assets/card-imports")) return apiResponse([
        {
          rowKey: "k1", approvedAt: "2026-10-01", merchantName: "우아한형제들",
          supplyExVat: 37_273, vat: 3_727, grossAmount: 41_000, expenseKind: "식비",
          cardCompany: "현대카드",
        },
      ]);
      return apiResponse({}, false, 500);
    });
    renderPage();

    const summary = await screen.findByLabelText("이 달 카드 카테고리별 합계");
    expect(await within(summary).findByText("카드 청구액 (명세서)")).toBeDefined();
    expect(within(summary).queryByText("일부 추정")).toBeNull();
    expect(within(summary).queryByText(/명세서, 일부/)).toBeNull();
  });

  /*
   * §136 B안 — 하단 합계도 서버가 준 청구액·거래 반영·미수집을 그대로 쓴다.
   */
  it("명세서가 있으면 청구액 아래에 같은 기간 거래 반영·미수집을 보여 준다 (§136 B안)", async () => {
    stubFetch((path) => {
      if (path.includes("/card-imports/row-keys")) return apiResponse([]);
      if (path.includes("/assets/card-imports/unclassified")) return apiResponse([]);
      if (path.includes("/assets/card-usage")) return apiResponse(usageWith([
        statementCompany("현대카드", 130_000, { reflected: 100_000, count: 1 }),
      ]));
      if (path.includes("/assets/card-imports")) return apiResponse([
        {
          rowKey: "k1", approvedAt: "2026-10-05", merchantName: "우아한형제들",
          supplyExVat: 90_909, vat: 9_091, grossAmount: 100_000, expenseKind: "식비", cardCompany: "현대카드",
        },
      ]);
      return apiResponse({}, false, 500);
    });
    renderPage();

    // 합계 블록은 카드 원장이 준비되는 즉시 뜬다 — 청구액 행은 **카드 사용 응답이 와야**
    // 나타나므로(지연 표시는 의도된 동작) 그 행을 먼저 기다린 뒤에 센다.
    const summary = await screen.findByLabelText("이 달 카드 카테고리별 합계");
    expect(await within(summary).findByText("카드 청구액 (명세서)")).toBeDefined();
    await waitFor(() => {
      expect(within(summary).getByText("130,000원")).toBeDefined();
      expect(within(summary).getByText("└ 거래 반영 (같은 기간)")).toBeDefined();
      expect(within(summary).getByText("└ 미수집")).toBeDefined();
      expect(within(summary).getByText("30,000원")).toBeDefined();
    });
    expect(screen.queryByText("추정")).toBeNull();
  });

  it("거래가 청구액과 같으면 미수집이 0원이다 (§136 B안)", async () => {
    stubFetch((path) => {
      if (path.includes("/card-imports/row-keys")) return apiResponse([]);
      if (path.includes("/assets/card-imports/unclassified")) return apiResponse([]);
      if (path.includes("/assets/card-usage")) return apiResponse(usageWith([
        statementCompany("현대카드", 100_000, { reflected: 100_000, count: 2 }),
      ]));
      if (path.includes("/assets/card-imports")) return apiResponse([
        {
          rowKey: "k1", approvedAt: "2026-10-05", merchantName: "통신요금",
          supplyExVat: 36_364, vat: 3_636, grossAmount: 40_000, expenseKind: "주거/통신", subCategory: "통신비", cardCompany: "현대카드",
        },
        {
          rowKey: "k2", approvedAt: "2026-10-06", merchantName: "동네마트",
          supplyExVat: 54_546, vat: 5_454, grossAmount: 60_000, expenseKind: "식비", subCategory: "장보기", cardCompany: "현대카드",
        },
      ]);
      return apiResponse({}, false, 500);
    });
    renderPage();

    const summary = await screen.findByLabelText("이 달 카드 카테고리별 합계");
    expect(await within(summary).findByText("카드 청구액 (명세서)")).toBeDefined();
    // 지출 합계·청구액·거래 반영이 모두 100,000원이다 — 합계를 교체하지 않는다는 뜻이다.
    await waitFor(() => expect(within(summary).getAllByText("100,000원").length).toBe(3));
    expect(within(summary).getByText("└ 미수집")).toBeDefined();
    expect(within(summary).getAllByText("0원").length).toBeGreaterThan(0);
  });

  it("미수집은 승인일 달력 월이 아니라 같은 기간 거래 합계 기준이다 (§136 B안)", async () => {
    stubFetch((path) => {
      if (path.includes("/card-imports/row-keys")) return apiResponse([]);
      if (path.includes("/assets/card-imports/unclassified")) return apiResponse([]);
      if (path.includes("/assets/card-usage")) return apiResponse(usageWith([
        statementCompany("현대카드", 55_000, { reflected: 100_000, count: 3 }),
      ]));
      if (path.includes("/assets/card-imports")) return apiResponse([
        {
          rowKey: "k1", approvedAt: "2026-10-05", merchantName: "통신요금",
          supplyExVat: 22_727, vat: 2_273, grossAmount: 25_000, expenseKind: "주거/통신", subCategory: "통신비", cardCompany: "현대카드",
        },
        {
          rowKey: "k2", approvedAt: "2026-10-06", merchantName: "우아한형제들",
          supplyExVat: 27_273, vat: 2_727, grossAmount: 30_000, expenseKind: "식비", subCategory: "장보기", cardCompany: "현대카드",
        },
        {
          rowKey: "k3", approvedAt: "2026-10-07", merchantName: "미분류상점",
          supplyExVat: 40_909, vat: 4_091, grossAmount: 45_000, expenseKind: "", cardCompany: "현대카드",
        },
      ]);
      return apiResponse({}, false, 500);
    });
    renderPage();

    const summary = await screen.findByLabelText("이 달 카드 카테고리별 합계");
    expect(await within(summary).findByText("카드 청구액 (명세서)")).toBeDefined();
    // 지출 합계(미분류 제외 55,000)와 청구액(55,000)은 같다. 거래 반영은 미분류까지 100,000.
    await waitFor(() => expect(within(summary).getAllByText("55,000원").length).toBe(2));
    expect(within(summary).getByText("└ 거래 반영 (같은 기간)")).toBeDefined();
    expect(within(summary).getByText("└ 미수집")).toBeDefined();
    expect(within(summary).getByText("초과 45,000원")).toBeDefined();
  });


  it("거래 반영이 청구액을 넘으면 '초과'로 표시한다 (§136 리뷰)", async () => {
    stubFetch((path) => {
      if (path.includes("/card-imports/row-keys")) return apiResponse([]);
      if (path.includes("/assets/card-imports/unclassified")) return apiResponse([]);
      if (path.includes("/assets/card-usage")) return apiResponse(usageWith([
        // 서버 계약은 부호 있는 값(-12,000) 그대로다.
        statementCompany("현대카드", 100_000, { reflected: 112_000, count: 2 }),
      ]));
      if (path.includes("/assets/card-imports")) return apiResponse([
        {
          rowKey: "k1", approvedAt: "2026-10-05", merchantName: "통신요금",
          supplyExVat: 36_364, vat: 3_636, grossAmount: 40_000, expenseKind: "주거/통신", subCategory: "통신비", cardCompany: "현대카드",
        },
      ]);
      return apiResponse({}, false, 500);
    });
    renderPage();

    const hero = await screen.findByRole("group", { name: "카드 사용 요약" });
    expect(within(hero).getByText("거래 반영 112,000원 · 초과 12,000원")).toBeDefined();
    const table = await screen.findByRole("table", { name: /카드사별 사용액/ });
    expect(within(table).getByText("초과 12,000원")).toBeDefined();
    const summary = screen.getByLabelText("이 달 카드 카테고리별 합계");
    await waitFor(() => expect(within(summary).getByText("초과 12,000원")).toBeDefined());
  });

  it("카드 원장이 실패하면 카드 단위 오류와 재시도가 뜬다 (§26 재사용)", async () => {
    stubFetch((path) => {
      if (path.includes("/card-imports/row-keys")) return apiResponse([]);
      if (path.includes("/assets/card-imports/unclassified")) return apiResponse([]);
      if (path.includes("/assets/card-usage")) return apiResponse(emptyUsage());
      if (path.includes("/assets/card-imports")) return apiResponse({}, false, 500);
      return apiResponse({}, false, 500);
    });
    renderPage();

    const alerts = await screen.findAllByText(/오류|실패|다시 시도|재시도|문제/i);
    expect(alerts.length).toBeGreaterThan(0);
  });

  it("카테고리 자동 분류 버튼은 reclassify 를 호출하고 결과를 안내한다 (§55.8)", async () => {
    const fetchMock = stubFetch((path, init) => {
      if (path.includes("/card-imports/reclassify") && init?.method === "POST") {
        return apiResponse({ total: 12, updated: 7 });
      }
      if (path.includes("/card-imports/row-keys")) return apiResponse([]);
      if (path.includes("/assets/card-imports/unclassified")) return apiResponse([]);
      if (path.includes("/assets/card-usage")) return apiResponse(emptyUsage());
      if (path.includes("/assets/card-imports")) {
        return apiResponse([
          { rowKey: "k1", approvedAt: "2026-10-01", merchantName: "스타벅스 강남점", supplyExVat: 4500, vat: 500, grossAmount: 5000, cardMasked: "1234", expenseKind: "식비" },
        ]);
      }
      return apiResponse({}, false, 500);
    });
    renderPage();

    fireEvent.click(await screen.findByRole("button", { name: "카테고리 자동 분류" }));

    await waitFor(() => expect(fetchMock).toHaveBeenCalledWith(
      "/api/v1/assets/card-imports/reclassify",
      expect.objectContaining({ method: "POST" }),
    ));
    expect(await screen.findByText(/12건 중 7건을 자동 분류했습니다/)).toBeDefined();
    // 재분류 후 카드 내역을 다시 읽어 카테고리 열과 카테고리별 합계가 갱신된다
    expect((await screen.findAllByText(/식비/)).length).toBeGreaterThan(0);
    expect(await screen.findByText("카테고리별 합계")).toBeDefined();
    // 표가 아니라 카드로 보여 준다 — 합계 블록 안에 table 이 없다
    const categoryTotals = screen.getByLabelText("이 달 카드 카테고리별 합계");
    expect(categoryTotals.querySelector("table")).toBeNull();
    expect(categoryTotals.textContent).toContain("지출 합계");
  });

  it("미분류 작업함에서 가맹점을 지정하면 그 자리에서 사라지고 되돌릴 수 있다 (§55.8)", async () => {
    const fetchMock = stubFetch((path, init) => {
      if (path.includes("/card-imports/merchant-category") && init?.method === "PATCH") {
        const body = JSON.parse(String(init.body));
        return apiResponse({ merchantName: body.merchantName, category: body.category, subCategory: body.subCategory ?? "", updatedRows: 2 });
      }
      if (path.includes("/card-imports/row-keys")) return apiResponse([]);
      if (path.includes("/assets/card-imports/unclassified")) {
        return apiResponse([
          { merchantName: "네이버페이", count: 2, grossTotal: 30_000, firstApprovedAt: "2026-09-01", lastApprovedAt: "2026-10-01" },
        ]);
      }
      if (path.includes("/assets/card-usage")) return apiResponse(emptyUsage());
      if (path.includes("/assets/card-imports")) {
        return apiResponse([
          { rowKey: "k1", approvedAt: "2026-09-01", merchantName: "네이버페이", supplyExVat: 9_000, vat: 1_000, grossAmount: 10_000, cardMasked: "1234", expenseKind: "" },
          { rowKey: "k2", approvedAt: "2026-10-01", merchantName: "네이버페이", supplyExVat: 18_000, vat: 2_000, grossAmount: 20_000, cardMasked: "1234", expenseKind: "unclassified" },
        ]);
      }
      return apiResponse({}, false, 500);
    });
    renderPage();

    // 작업함: 금액 큰 순으로 가맹점 묶음이 뜨고 남은 건수가 보인다
    expect(await screen.findByText("남은 가맹점 1개")).toBeDefined();
    expect(screen.getAllByText("30,000원").length).toBeGreaterThan(0);

    // 분류 Select 는 행 탭으로 여는 편집 행에만 있다(모바일에서 clip 되는 meta 열에 두지 않는다).
    fireEvent.click(await screen.findByRole("button", { name: "네이버페이 분류 편집" }));
    const combo = await screen.findByRole("combobox", { name: "네이버페이 카테고리 지정" });
    fireEvent.mouseDown(combo);
    fireEvent.click(await screen.findByTitle("쇼핑/생활"));

    await waitFor(() => {
      const patch = fetchMock.mock.calls.find((c) => (c[1]?.method ?? "GET") === "PATCH");
      expect(patch).toBeDefined();
      expect(JSON.parse(String(patch?.[1]?.body))).toEqual({ merchantName: "네이버페이", category: "쇼핑/생활", subCategory: "" });
    });
    // 묶음은 재조회 없이 사라지고, 되돌리기 버튼이 뜬다
    expect(await screen.findByText("미분류 1개 가맹점을 모두 정리했습니다.")).toBeDefined();
    const undoBtn = await screen.findByRole("button", { name: "되돌리기" });
    expect(screen.queryByText("남은 가맹점 1개")).toBeNull();

    fireEvent.click(undoBtn);
    await waitFor(() => {
      const patches = fetchMock.mock.calls.filter((c) => (c[1]?.method ?? "GET") === "PATCH");
      expect(patches.length).toBe(2);
      expect(JSON.parse(String(patches[1]?.[1]?.body))).toEqual({ merchantName: "네이버페이", category: "", subCategory: "" });
    });
    // 되돌리면 묶음이 작업함에 다시 나타난다
    expect(await screen.findByText("남은 가맹점 1개")).toBeDefined();
    expect(screen.queryByRole("button", { name: "되돌리기" })).toBeNull();
  });

  it("미분류 검색 버튼 이름은 동작과 일치한다 — clear·표시 초기화, '검색' 버튼은 없다 (#46)", async () => {
    stubFetch(unclassifiedStub([
      { merchantName: "네이버페이", count: 2, grossTotal: 30_000, firstApprovedAt: "2026-09-01", lastApprovedAt: "2026-10-01" },
      { merchantName: "동네세탁", count: 1, grossTotal: 12_000, firstApprovedAt: "2026-09-02", lastApprovedAt: "2026-10-02" },
    ]));
    renderPage();

    const input = (await screen.findByLabelText("미분류 가맹점 검색")) as HTMLInputElement;
    // 값이 없으면 clear 버튼은 렌더되지 않는다(antd allowClear 와 같은 동작).
    expect(screen.queryByRole("button", { name: "검색어 지우기" })).toBeNull();

    // 오른쪽 버튼은 검색이 아니라 "표시 수 초기화"다 — 이 이름이 곧 계약이다.
    const reset = screen.getByRole("button", { name: "표시 초기화" });
    expect(reset.className).toContain("af-search-reset");
    // "검색" 이라는 이름의 버튼은 없어야 한다(필터는 입력 즉시 — 오해 방지).
    expect(screen.queryByRole("button", { name: "검색" })).toBeNull();

    // 입력 즉시 거르는 동작은 그대로다(§55.8).
    fireEvent.change(input, { target: { value: "네이버" } });
    await waitFor(() => expect(screen.queryByText("동네세탁")).toBeNull());
    expect(screen.getByText("남은 가맹점 2개")).toBeDefined();

    // clear 버튼: 한국어 이름 + 자체 44 박스 훅(히트는 e2e 실측).
    const clear = screen.getByRole("button", { name: "검색어 지우기" });
    expect(clear.className).toContain("af-search-clear");

    fireEvent.click(clear);
    // 값 비우기 + 포커스 유지(버튼이 사라지므로 입력으로 되돌린다).
    expect(input.value).toBe("");
    expect(document.activeElement).toBe(input);
    expect(screen.queryByRole("button", { name: "검색어 지우기" })).toBeNull();
    expect(await screen.findByText("동네세탁")).toBeDefined();
  });

  /*
   * #46 후속: Enter 는 아무 동작도 하지 않고, "표시 초기화"는 더 보기로 늘어난
   * 표시 수만 첫 묶음(10)으로 되돌린다. 검색어를 바꾸지 않는다.
   */
  it("Enter 는 무동작이고 표시 초기화만 표시 수를 10 으로 되돌린다 (#46)", async () => {
    const groups = Array.from({ length: 12 }, (_, i) => ({
      merchantName: `가맹점${i + 1}`,
      count: 1,
      grossTotal: 10_000 * (12 - i),
      firstApprovedAt: "2026-09-01",
      lastApprovedAt: "2026-10-01",
    }));
    stubFetch(unclassifiedStub(groups));
    renderPage();

    const input = (await screen.findByLabelText("미분류 가맹점 검색")) as HTMLInputElement;
    const rows = () => screen.queryAllByRole("button", { name: / 분류 편집$/ }).length;
    await waitFor(() => expect(rows()).toBe(10));

    fireEvent.click(screen.getByRole("button", { name: /더 보기/ }));
    expect(rows()).toBe(12);

    // Enter — 표시 수·검색어 어느 것도 바뀌지 않는다.
    fireEvent.keyDown(input, { key: "Enter", code: "Enter" });
    fireEvent.keyUp(input, { key: "Enter", code: "Enter" });
    expect(rows()).toBe(12);
    expect(input.value).toBe("");

    fireEvent.click(screen.getByRole("button", { name: "표시 초기화" }));
    expect(rows()).toBe(10);
    // 초기화는 검색어를 지우지 않는다(그건 clear 버튼의 일이다).
    expect(input.value).toBe("");
  });

  it("미분류만 보기 필터는 분류된 행을 숨긴다 (§55.8)", async () => {
    stubFetch((path) => {
      if (path.includes("/card-imports/row-keys")) return apiResponse([]);
      if (path.includes("/assets/card-imports/unclassified")) return apiResponse([]);
      if (path.includes("/assets/card-usage")) return apiResponse(emptyUsage());
      if (path.includes("/assets/card-imports")) {
        return apiResponse([
          { rowKey: "k1", approvedAt: "2026-10-01", merchantName: "분류된상점", supplyExVat: 4_500, vat: 500, grossAmount: 5_000, expenseKind: "식비" },
          { rowKey: "k2", approvedAt: "2026-10-02", merchantName: "미분류상점", supplyExVat: 9_000, vat: 1_000, grossAmount: 10_000, expenseKind: "" },
        ]);
      }
      return apiResponse({}, false, 500);
    });
    renderPage();

    expect(await screen.findByText("분류된상점")).toBeDefined();
    expect(screen.getByText("미분류상점")).toBeDefined();

    fireEvent.click(screen.getByRole("checkbox", { name: /미분류만 보기/ }));
    await waitFor(() => expect(screen.queryByText("분류된상점")).toBeNull());
    expect(screen.getByText("미분류상점")).toBeDefined();

    fireEvent.click(screen.getByRole("checkbox", { name: /미분류만 보기/ }));
    expect(await screen.findByText("분류된상점")).toBeDefined();
  });

  it("CSV 다운로드는 '미분류만 보기'와 무관하게 월 전체를 내보낸다", async () => {
    stubFetch((path) => {
      if (path.includes("/card-imports/row-keys")) return apiResponse([]);
      if (path.includes("/assets/card-imports/unclassified")) return apiResponse([]);
      if (path.includes("/assets/card-usage")) return apiResponse(emptyUsage());
      if (path.includes("/assets/card-imports")) {
        return apiResponse([
          { rowKey: "k1", approvedAt: "2026-10-01", merchantName: "분류된상점", supplyExVat: 4_500, vat: 500, grossAmount: 5_000, expenseKind: "식비" },
          { rowKey: "k2", approvedAt: "2026-10-02", merchantName: "미분류상점", supplyExVat: 9_000, vat: 1_000, grossAmount: 10_000, expenseKind: "" },
        ]);
      }
      return apiResponse({}, false, 500);
    });
    renderPage();

    expect(await screen.findByText("분류된상점")).toBeDefined();
    fireEvent.click(screen.getByRole("checkbox", { name: /미분류만 보기/ }));
    await waitFor(() => expect(screen.queryByText("분류된상점")).toBeNull());

    const blobs: Blob[] = [];
    const originalCreate = URL.createObjectURL;
    const originalRevoke = URL.revokeObjectURL;
    const createObjectURL = vi.fn((blob: Blob) => {
      blobs.push(blob);
      return "blob:csv";
    });
    const clickSpy = vi.spyOn(HTMLAnchorElement.prototype, "click").mockImplementation(() => {});
    URL.createObjectURL = createObjectURL as typeof URL.createObjectURL;
    URL.revokeObjectURL = vi.fn() as typeof URL.revokeObjectURL;
    try {
      fireEvent.click(screen.getByRole("button", { name: "CSV 다운로드" }));
      await waitFor(() => expect(createObjectURL).toHaveBeenCalledTimes(1));
      const text = await blobs[0]!.text();
      // 필터가 켜져 있어도 화면에서 숨은 분류된 행까지 내보낸다(A안).
      expect(text).toContain("분류된상점");
      expect(text).toContain("미분류상점");
      // 첫 바이트가 UTF-8 BOM 이고, BOM 만 있는 빈 줄이 없다.
      // (Blob.text() 는 UTF-8 디코딩 때 선두 BOM 을 제거하므로 바이트로 확인한다.)
      const bytes = new Uint8Array(await blobs[0]!.arrayBuffer());
      expect([bytes[0], bytes[1], bytes[2]]).toEqual([0xef, 0xbb, 0xbf]);
      expect(text.split("\n")[0]).toBe("날짜,사용처(가맹점),금액,카테고리,세부 분류");
    } finally {
      URL.createObjectURL = originalCreate;
      URL.revokeObjectURL = originalRevoke;
      clickSpy.mockRestore();
    }
  });

  it("카테고리를 바꿔도 목록을 다시 읽지 않는다 (§55.8)", async () => {
    const rows = Array.from({ length: 12 }, (_, i) => ({
      rowKey: `k${i + 1}`,
      approvedAt: `2026-10-${String(i + 1).padStart(2, "0")}`,
      merchantName: `가맹점${i + 1}`,
      supplyExVat: 9_000,
      vat: 1_000,
      grossAmount: 10_000,
      cardMasked: "1234",
      expenseKind: "",
      memberRelation: i % 2 === 0 ? "본인" : "가족",
    }));
    const fetchMock = stubFetch((path, init) => {
      if (path.includes("/card-imports/category") && init?.method === "PATCH") {
        const body = JSON.parse(String(init.body));
        const row = rows.find((r) => r.rowKey === body.rowKey);
        return apiResponse({ rowKey: body.rowKey, merchantName: row?.merchantName, category: body.category, subCategory: body.subCategory ?? "", updatedRows: 1 });
      }
      if (path.includes("/card-imports/row-keys")) return apiResponse([]);
      if (path.includes("/assets/card-imports/unclassified")) return apiResponse([]);
      if (path.includes("/assets/card-usage")) return apiResponse(emptyUsage());
      if (path.includes("/assets/card-imports")) return apiResponse(rows);
      return apiResponse({}, false, 500);
    });
    renderPage();

    await screen.findByText("가맹점1");
    // 본인/가족 구분 배지가 노출된다
    expect(screen.getAllByText("본인").length).toBeGreaterThan(0);
    expect(screen.getAllByText("가족").length).toBeGreaterThan(0);

    // 첫 번째 가맹점을 분류하면 PATCH 만 날아가고 카드 내역 GET 은 다시 일어나지 않는다
    // 분류 Select 는 행 탭으로 여는 편집 행에만 있다.
    fireEvent.click(await screen.findByRole("button", { name: "가맹점1 분류 편집" }));
    const combo = await screen.findByRole("combobox", { name: "가맹점1 카테고리" });
    fireEvent.mouseDown(combo);
    fireEvent.click(await screen.findByTitle("식비"));

    await waitFor(() => {
      const patch = fetchMock.mock.calls.find((c) => (c[1]?.method ?? "GET") === "PATCH");
      expect(patch).toBeDefined();
      expect(JSON.parse(String(patch?.[1]?.body))).toEqual({ rowKey: "k1", category: "식비", subCategory: "" });
    });

    // 목록이 재조회되지 않아 동일한 가맹점이 그대로 남는다
    const cardGets = fetchMock.mock.calls.filter(([url, init]) =>
      String(url).includes("/assets/card-imports")
      && !String(url).includes("/unclassified")
      && !String(url).includes("/row-keys")
      && !String(url).includes("/statements")
      && !String(url).includes("/by-card")
      && (init?.method ?? "GET") === "GET");
    expect(cardGets.length).toBe(1);
    expect(screen.getByText("가맹점1")).toBeDefined();
  });

  it("총계 라벨의 건수는 nowrap 으로 묶여 '건' 만 다음 줄에 남지 않는다 (#34 C-11)", async () => {
    stubFetch((path) => {
      if (path.includes("/card-imports/row-keys")) return apiResponse([]);
      if (path.includes("/assets/card-imports/unclassified")) return apiResponse([]);
      if (path.includes("/assets/card-usage")) return apiResponse(emptyUsage());
      if (path.includes("/assets/card-imports")) return apiResponse([
        { rowKey: "k1", approvedAt: "2026-10-01", merchantName: "우아한형제들", supplyExVat: 37_273, vat: 3_727, grossAmount: 41_000, expenseKind: "식비" },
        { rowKey: "k2", approvedAt: "2026-10-02", merchantName: "GS25", supplyExVat: 2_909, vat: 291, grossAmount: 3_200, expenseKind: "식비" },
      ]);
      return apiResponse({}, false, 500);
    });
    renderPage();

    const summary = await screen.findByLabelText("이 달 카드 카테고리별 합계");
    const label = summary.querySelector("div > span");
    expect(label?.textContent).toContain("지출 합계");
    // 라벨은 어절 단위로만 끊고, "· 2건" 은 한 덩어리로 둔다.
    expect((label as HTMLElement).style.wordBreak).toBe("keep-all");
    const count = label?.querySelector("span");
    expect(count?.textContent).toBe("· 2건");
    expect((count as HTMLElement).style.whiteSpace).toBe("nowrap");
  });

  it("카드 업로드 패널이 카드내역 탭에 있다 (§58)", async () => {
    stubFetch((path) => {
      if (path.includes("/card-imports/row-keys")) return apiResponse([]);
      if (path.includes("/assets/card-imports/unclassified")) return apiResponse([]);
      if (path.includes("/assets/card-usage")) return apiResponse(emptyUsage());
      if (path.includes("/assets/card-imports")) return apiResponse([]);
      return apiResponse({}, false, 500);
    });
    renderPage();

    expect(await screen.findByRole("heading", { name: "카드 내역 가져오기" })).toBeDefined();
    expect(await screen.findByTestId("card-file")).toBeDefined();
  });
});
