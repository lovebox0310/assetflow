import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import { cleanup, fireEvent, render, screen, waitFor, within } from "@testing-library/react";
import { DashboardPage } from "./DashboardPage";
import { clearInflight } from "../api/client";
import { clearToken, isAuthenticated, saveToken } from "../auth/authStore";
import { dashboardMock } from "../data/dashboardMock";
import { findAllByTextContent, findByTextContent, getByTextContent, queryByTextContent } from "../test/query";

/**
 * Issue 7 AC: 정상/지연(로딩)/실패(오류+재시도) 시나리오를 실제 fetch 교체로 검증한다.
 * fetch 는 §38 포맷으로 응답하는 대역이고, 지연은 임의 sleep 이 아니라
 * 아직 resolve 되지 않은 Promise 로 만든다 (타이밍 운 금지).
 */

type Handler = (path: string) => Response | Promise<Response>;

/** 현금흐름 창은 오늘 기준(§35.1). 고정 월에 묶이지 않도록 상대 월 키를 만든다. */
function monthKey(offset: number): string {
  const d = new Date();
  d.setDate(1);
  d.setMonth(d.getMonth() - offset);
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}`;
}

function stubFetch(handler: Handler) {
  const fetchMock = vi.fn((input: RequestInfo | URL) =>
    Promise.resolve(handler(String(input))),
  );
  vi.stubGlobal("fetch", fetchMock);
  return fetchMock;
}

function apiResponse(data: unknown, ok = true, status = 200): Response {
  const body = ok
    ? { code: "OK", message: "loaded", data }
    : { code: "INTERNAL_ERROR", message: "Internal server error", details: "", timestamp: "" };
  return { ok, status, json: async () => body } as Response;
}

function route(path: string): Response | Promise<Response> {
  if (path.includes("/dashboard/summary")) return apiResponse(dashboardMock);
  // §59: 비상금 계좌와 카드지출 카테고리 기준
  if (path.includes("/settings")) {
    return apiResponse({
      id: 1,
      email: "user@example.com",
      displayName: "사용자",
      targetMonths: 6,
      emergencyAccountIds: ["c1"],
      emergencyAvgMonths: 3,
      emergencyCategories: ["식비"],
    });
  }
  if (path.includes("/dashboard/cashflow")) {
    return apiResponse([
      { month: monthKey(0), income: 8_200_000, vatSetAside: 0, expenses: 4_960_000, balance: 3_240_000 },
      { month: monthKey(1), income: 7_950_000, vatSetAside: 0, expenses: 5_310_000, balance: 2_640_000 },
      { month: monthKey(2), income: 8_200_000, vatSetAside: 0, expenses: 4_720_000, balance: 3_480_000 },
    ]);
  }
  // §57: 지출 추이 — 현재 월과 한 달 전의 대분류 합계
  if (path.includes("/card-imports/monthly-categories")) {
    return apiResponse([
      { month: monthKey(0), category: "식비", gross: 1_200_000 },
      { month: monthKey(1), category: "식비", gross: 900_000 },
      { month: monthKey(1), category: "미분류", gross: 10_000 },
    ]);
  }
  // 카드사·소유 구분별 월별 집계
  if (path.includes("/card-imports/by-card")) {
    return apiResponse([
      { month: monthKey(1), cardCompany: "현대카드", memberRelation: "본인", count: 3, grossAmount: 100_000 },
      { month: monthKey(1), cardCompany: "현대카드", memberRelation: "가족", count: 2, grossAmount: 80_000 },
      { month: monthKey(0), cardCompany: "삼성카드", memberRelation: "본인", count: 1, grossAmount: 50_000 },
    ]);
  }
  // §57.9: 수입 막대 — 최근 달은 확정(실수입+부가세통장), 그 이전 달은 미확정(행 없음)
  if (path.includes("/dashboard/monthly-income")) {
    return apiResponse([{ month: monthKey(0), income: 8_200_000, vatSetAside: 0, disposableIncome: 8_200_000 }]);
  }
  return apiResponse({}, false, 500);
}

describe("DashboardPage FE-BE 연동 (Issue 7)", () => {
  afterEach(() => {
    cleanup();
    vi.unstubAllGlobals();
    // dedupe 의 in-flight 맵은 모듈 단위다 — 끝나지 않는 fetch 를 심은 테스트가
    // 멈춘 Promise 를 남기므로 테스트마다 비운다.
    clearInflight();
  });

  beforeEach(() => {
    clearToken();
    saveToken("tok", Date.now() + 60_000);
  });

  it("핵심 카드 3종을 첫 화면에 배치한다 (§74 — 자산 구성비 카드 제거)", () => {
    stubFetch(route);
    render(<DashboardPage onLogout={() => {}} />);
    expect(screen.getByRole("heading", { name: "핵심 지표" })).toBeDefined();
    for (const title of ["순자산", "월 수지", "비상금 유지 개월"]) {
      expect(screen.getAllByText(title).length).toBeGreaterThan(0);
    }
    // 구성비는 지표 카드가 아니라 도넛 섹션에만 있다.
    expect(document.querySelectorAll(".ant-col-lg-8")).toHaveLength(3);
  });

  it("카드 금액이 혼합(명세서+승인일)이면 월 수지 옆에 '일부 추정' 배지를 붙인다 (이슈 #56)", async () => {
    stubFetch((path) => {
      if (path.includes("/dashboard/summary")) {
        return apiResponse({ ...dashboardMock, monthly: { ...dashboardMock.monthly, cardSource: "mixed" } });
      }
      return route(path);
    });
    render(<DashboardPage onLogout={() => {}} />);
    const badge = await screen.findByText("일부 추정");
    expect(badge.getAttribute("title")).toBe("일부 카드사는 명세서가 없어 승인일 기준으로 계산했습니다");
  });

  it("카드 금액이 전부 명세서면 '일부 추정' 배지가 없다 (이슈 #56)", async () => {
    stubFetch((path) => {
      if (path.includes("/dashboard/summary")) {
        return apiResponse({ ...dashboardMock, monthly: { ...dashboardMock.monthly, cardSource: "statement" } });
      }
      return route(path);
    });
    render(<DashboardPage onLogout={() => {}} />);
    // 지표가 그려진 뒤에 본다 — "아직 안 렌더됨"과 "정말 없음"을 구분한다.
    await findByTextContent(document.body, "691,844,440원");
    expect(screen.queryByText("일부 추정")).toBeNull();
  });

  it("영역 순서가 정보구조와 일치한다 (지표→구성비→현금→카드→지출추이→투자추이→현금흐름)", async () => {
    stubFetch(route);
    render(<DashboardPage onLogout={() => {}} />);
    // 로딩이 끝나야 컨테이너에 실측 가능한 콘텐츠가 채워진다.
    await findByTextContent(document.body, "691,844,440원");
    const headings = screen.getAllByRole("heading", { level: 2 });
    const titles = headings.map((h) => h.textContent);
    expect(titles).toEqual([
      "핵심 지표",
      "자산 구성비",
      expect.stringMatching(/^비상금/),
      "카드별 본인·가족 사용 내역",
      "지출 추이",
      // 이슈 #52: 투자 추이는 현금흐름 앞에 온다(투자 → 현금 순서).
      "투자 추이",
      "월별 현금흐름",
    ]);
  });

  it("헤더의 로그아웃은 토큰을 지우고 onLogout 을 부른다 (§21 승계)", () => {
    stubFetch(route);
    const onLogout = vi.fn();
    render(<DashboardPage onLogout={onLogout} />);
    fireEvent.click(screen.getByRole("button", { name: /로그아웃/ }));
    expect(isAuthenticated()).toBe(false);
    expect(onLogout).toHaveBeenCalledTimes(1);
  });

  it("핵심 카드는 §74 분할(span 24/12/8)을 antd Col 계약대로 입힌다", () => {
    stubFetch(route);
    render(<DashboardPage onLogout={() => {}} />);
    const cols = document.querySelectorAll(".ant-col-xs-24.ant-col-md-12.ant-col-lg-8");
    expect(cols.length).toBe(3);
  });

  it("§74: 섹션마다 해당 화면으로 가는 링크 5개가 있고 클릭 시 콜백을 부른다", async () => {
    stubFetch(route);
    const onOpenAssets = vi.fn();
    const onOpenExpenses = vi.fn();
    const onOpenCards = vi.fn();
    render(
      <DashboardPage
        onLogout={() => {}}
        onOpenAssets={onOpenAssets}
        onOpenExpenses={onOpenExpenses}
        onOpenCards={onOpenCards}
      />,
    );
    await findByTextContent(document.body, "691,844,440원");

    fireEvent.click(screen.getByRole("button", { name: "자산 화면 보기 — 자산 구성비" }));
    expect(onOpenAssets).toHaveBeenCalledTimes(1);
    fireEvent.click(screen.getByRole("button", { name: "자산 화면 보기 — 비상금 계좌" }));
    expect(onOpenAssets).toHaveBeenCalledTimes(2);

    fireEvent.click(screen.getByRole("button", { name: "카드내역 보기 — 카드별 사용 내역" }));
    expect(onOpenCards).toHaveBeenCalledTimes(1);

    fireEvent.click(screen.getByRole("button", { name: "지출 화면 보기 — 지출 추이" }));
    fireEvent.click(screen.getByRole("button", { name: "지출 화면 보기 — 월별 현금흐름" }));
    expect(onOpenExpenses).toHaveBeenCalledTimes(2);

    // 화면에 보이는 라벨은 표 그대로다.
    expect(screen.getAllByText("자산 화면 보기")).toHaveLength(2);
    expect(screen.getAllByText("지출 화면 보기")).toHaveLength(2);
    expect(screen.getByText("카드내역 보기")).toBeDefined();
  });

  it("정상 응답 시 카드에 계산·포맷된 값과 비상금 계좌가 노출된다 (§26 AC)", async () => {
    stubFetch(route);
    render(<DashboardPage onLogout={() => {}} />);

    // 순자산 691,844,440 → 691,844,440원 / 월 수지 +3,240,000 → +3,240,000원 (정확 표기)
    // 비상금: 통장 18,500,000 ÷ (필수 2,317,180 + 식비 평균 900,000) = 5.75 → 5.8개월
    expect(await findByTextContent(document.body, "691,844,440원")).toBeDefined();
    // 카드와 현금흐름 표가 같은 금액 체계를 쓴다 — 두 인스턴스 모두 잡혀야 한다.
    const balanceMatches = await findAllByTextContent(document.body, "+3,240,000원");
    expect(balanceMatches.length).toBeGreaterThanOrEqual(2);
    // 순자산의 보조 문구는 값(순자산)을 반복하지 않고 자산·부채 구성을 보여 준다.
    expect(
      screen.getByText("자산 761,200,000원 · 부채 69,355,560원"),
    ).toBeDefined();
    const netWorthCard = screen.getByRole("heading", { name: "순자산" }).closest(".ant-card");
    if (!netWorthCard) throw new Error("순자산 카드 없음");
    const netWorthValue = netWorthCard.querySelector(".af-metric-value")?.textContent;
    const netWorthHint = netWorthCard.querySelector(".af-metric-hint")?.textContent;
    expect(netWorthValue).toBe("691,844,440원");
    expect(netWorthHint).not.toBe(netWorthValue);
    expect(await findByTextContent(document.body, "5.75개월")).toBeDefined();
    expect(screen.getByText(/예측 비상금 19,303,080원/)).toBeDefined();
    expect(screen.getByText(/목표 6개월/)).toBeDefined();
    expect(screen.getByRole("heading", { name: "비상금 유지 개월" })).toBeDefined();
    // §74: 구성비는 도넛 범례에만 남는다 — 지표 카드의 "비중 · 금액" 목록은 제거됐다.
    const compositionLegend = await screen.findByLabelText("자산 구성비 범례");
    expect(within(compositionLegend).getAllByText("부동산·기타").length).toBeGreaterThan(0);
    expect(within(compositionLegend).getByText("84.1%")).toBeDefined();
    expect(screen.queryByText("84.1% · 6.4억")).toBeNull();
    expect(document.querySelector(".af-composition")).toBeNull();
    // 비상금 계좌 섹션: 지정된 계좌가 카드형으로 이름·금액·비중과 함께 렌더
    expect(screen.getByText("우리 파킹통장")).toBeDefined();
    expect(screen.getByText("비상금의 100.0%")).toBeDefined();
    // §59 설정의 비상금 계좌(c1)에 태그가 붙는다.
    await waitFor(() => {
      const tagged = document.querySelector(".af-cash-item--emergency");
      expect(tagged?.textContent).toContain("우리 파킹통장");
      expect(tagged?.textContent).toContain("비상금");
    });
    expect(document.querySelectorAll(".af-cash-item--emergency")).toHaveLength(1);
    // 월별 현금흐름 표: 확정 3개월이 최신순으로 나온다
    const cashflowSection = screen.getByRole("region", { name: "월별 현금흐름" });
    expect(within(cashflowSection).getByText(monthKey(0))).toBeDefined();
    expect(within(cashflowSection).getByText(monthKey(1))).toBeDefined();
    expect(within(cashflowSection).getByText(monthKey(2))).toBeDefined();
    // 수지는 그 달 수입 − 부가세통장 이체 − 그 달 지출만 보여 준다(이전 달 누적 아님).
    // 2026-10: 8,200,000 − 0 − 4,960,000 = +3,240,000 → +3,240,000원
    // 2026-09: 7,950,000 − 0 − 5,310,000 = +2,640,000 → +2,640,000원
    expect(within(cashflowSection).getByText("+2,640,000원")).toBeDefined();
    expect(within(cashflowSection).queryByText("+5,880,000원")).toBeNull();
    // 4열 모두 축약 없이 정확 표기(1,234,567원)다.
    expect(within(cashflowSection).getAllByText("8,200,000원").length).toBeGreaterThan(0);
    expect(within(cashflowSection).getAllByText("4,960,000원").length).toBeGreaterThan(0);
    expect(within(cashflowSection).getAllByText("7,950,000원").length).toBeGreaterThan(0);
    // 축약 표기는 더 이상 쓰지 않는다.
    expect(within(cashflowSection).queryByText("820.0만")).toBeNull();
    // 모바일 보조줄: 수입·지출이 한 줄, 부가세가 다음 줄 — 금액은 정확 표기 그대로.
    const cashSubs = cashflowSection.querySelectorAll(".af-cash-sub");
    expect(cashSubs.length).toBe(3);
    const firstSub = cashSubs[0];
    expect(firstSub?.textContent).toContain("수입 8,200,000원");
    expect(firstSub?.textContent).toContain("지출 4,960,000원");
    expect(firstSub?.textContent).toContain("부가세 0원");
    // 두 번째 줄(부가세)이 별도 행이라는 구조를 DOM 으로 확인한다.
    const subRows = firstSub?.querySelectorAll(".af-cash-sub__row");
    expect(subRows?.length).toBe(2);
    expect(subRows?.[1]?.textContent).toBe("부가세 0원");

    // 스위치를 켜면 같은 월 사용액 기준의 투자금 유지 개월(16.9개월)로 전환된다.
    const toggle = screen.getByRole("switch", { name: /비상금 유지 개월 모드 전환/ });
    fireEvent.click(toggle);
    expect(await findByTextContent(document.body, "16.94개월")).toBeDefined();
    expect(screen.getByRole("heading", { name: "투자금 유지 개월" })).toBeDefined();
    // 토글 전에는 비상금 값이 실제로 렌더된다(위 findByTextContent 확인). 토글 후 그 값이 사라져야 한다.
    expect(queryByTextContent(document.body, "5.75개월")).toBeNull();
  });

  it("기준 설정 버튼으로 비상금 설정 모달을 연다 (§59)", async () => {
    stubFetch(route);
    render(<DashboardPage onLogout={() => {}} />);

    await findByTextContent(document.body, "691,844,440원");
    fireEvent.click(screen.getByRole("button", { name: "기준 설정" }));
    const modal = await screen.findByRole("dialog");
    expect(within(modal).getByText("비상금 유지 개월 기준")).toBeDefined();
    expect(within(modal).getByLabelText("비상금 계좌")).toBeDefined();
    expect(within(modal).getByText("카드 데이터 1/3개월 집계")).toBeDefined();
  });

  it("요청 중에는 로딩(스켈레톤)이 보인다 (§26 AC)", () => {
    // resolve 시키지 않은 fetch: 로딩이 무기한 유지되는 대신 테스트는 스켈레톤만 확인한다.
    stubFetch(() => new Promise<Response>(() => {}));
    render(<DashboardPage onLogout={() => {}} />);
    expect(document.querySelectorAll(".ant-skeleton").length).toBeGreaterThan(0);
    // 아직 값은 없다
    expect(queryByTextContent(document.body, "691,844,440원")).toBeNull();
  });

  it("API 실패 시 카드 단위 오류 UI와 재시도가 뜬다 (§26 AC)", async () => {
    let fail = true;
    stubFetch((path) => (path.includes("/dashboard/summary") && fail ? apiResponse(null, false, 500) : route(path)));
    render(<DashboardPage onLogout={() => {}} />);

    // summary 만 실패: 오류 UI 표시 (카드+섹션 6개 동시 오류 → findAll)
    await screen.findAllByText("데이터를 불러오지 못했습니다");
    expect(queryByTextContent(document.body, "691,844,440원")).toBeNull();
    // cashflow 는 summary 실패와 무관하게 복구된다 (카드 단위 복구 우선)
    const cashflowSection2 = await screen.findByRole("region", { name: "월별 현금흐름" });
    expect(within(cashflowSection2).getByText(monthKey(0))).toBeDefined();

    // 재시도: 서버가 정상 응답으로 바뀌면 카드가 복구된다
    fail = false;
    const retry = screen.getAllByRole("button", { name: /재시도/ })[0];
    if (!retry) throw new Error("재시도 버튼 없음");
    fireEvent.click(retry);
    await waitFor(() => expect(getByTextContent(document.body, "691,844,440원")).toBeDefined());
  });

  it("인증 실패(401)는 네트워크 오류와 구분된 문구를 보여 준다 (§26 연동 기준)", async () => {
    stubFetch((path) =>
      path.includes("/dashboard/summary")
        ? { ok: false, status: 401, json: async () => ({ code: "AUTH_REQUIRED", message: "Authentication required" }) } as Response
        : route(path),
    );
    render(<DashboardPage onLogout={() => {}} />);
    // 사용자 친화 인증 문구가 오류 설명에 노출된다
    await screen.findAllByText("데이터를 불러오지 못했습니다");
    expect((await screen.findAllByText("로그인이 만료되었습니다. 다시 로그인해 주세요.")).length).toBeGreaterThan(0);
  });

  it("빈 데이터는 '데이터가 없습니다' 상태로 보인다 (§26 AC)", async () => {
    stubFetch((path) =>
      path.includes("/dashboard/summary")
        ? apiResponse({ asOf: "2026-10", assets: [], liabilities: [], monthly: { income: 0, vatSetAside: 0, expenses: 0, essentialExpenses: 0, essentialComplete: false, balance: 0 } })
        : apiResponse([]),
    );
    render(<DashboardPage onLogout={() => {}} />);
    expect((await screen.findAllByText("데이터가 없습니다")).length).toBeGreaterThan(0);
    expect(queryByTextContent(document.body, "691,844,440원")).toBeNull();
  });

  it("현금흐름은 6개월 창을 보여 주고 미확정 월을 명시한다 (#73 AC)", async () => {
    stubFetch(route);
    render(<DashboardPage onLogout={() => {}} />);
    const cashflowSection3 = await screen.findByRole("region", { name: "월별 현금흐름" });

    // 확정 3개월 + 미확정 3개월 = 6개월 창
    // 데스크톱(표)과 모바일(카드 리스트) 어느 쪽이든 월 6개가 한 번씩 나온다.
    expect(within(cashflowSection3).getAllByText(/^\d{4}-\d{2}$/).length).toBe(6);
    expect(screen.getByText(/확정 3개월 · 미확정 3개월/)).toBeDefined();
    expect(within(cashflowSection3).getAllByText("미확정").length).toBe(3);
    // 창의 가장 오래된 월까지 자리를 지킨다 (0원으로 채우지 않는다)
    expect(within(cashflowSection3).getByText(monthKey(5))).toBeDefined();
  });

  it("'비상금 계좌' 섹션은 지정된 계좌만 보여 준다 (#73 AC, §62)", async () => {
    const oneCash = {
      ...dashboardMock,
      assets: [
        { id: "c1", type: "cash" as const, name: "우리 파킹통장", value: 18_500_000 },
        { id: "d1", type: "deposit" as const, name: "우리 예적금", value: 42_000_000 },
      ],
    };
    stubFetch((path) =>
      path.includes("/dashboard/summary") ? apiResponse(oneCash) : route(path),
    );
    render(<DashboardPage onLogout={() => {}} />);
    expect(await screen.findByRole("heading", { name: "비상금 계좌" })).toBeDefined();
    expect(screen.getByText("우리 파킹통장")).toBeDefined();
    expect(screen.queryByText("우리 예적금")).toBeNull();
  });

  it("재요청 시 진행 중 요청은 중복으로 나가지 않는다 (§26 연동 기준)", async () => {
    const fetchMock = stubFetch(route);
    render(<DashboardPage onLogout={() => {}} />);
    await findByTextContent(document.body, "691,844,440원");
    // mount 1회 로딩에서 summary 1회 + cashflow 1회
    const summaryCalls = fetchMock.mock.calls.filter((c) => String(c[0]).includes("/dashboard/summary")).length;
    expect(summaryCalls).toBe(1);
  });

  it("지출 추이는 기본 최근 12개월 범위로 1회 조회한다 (§57)", async () => {
    const fetchMock = stubFetch(route);
    render(<DashboardPage onLogout={() => {}} />);
    await findByTextContent(document.body, "691,844,440원");

    const trendCalls = fetchMock.mock.calls.filter((c) =>
      String(c[0]).includes("/card-imports/monthly-categories") &&
      !String(c[0]).includes("source=card"),
    );
    expect(trendCalls.length).toBe(1);
    // 기본 범위 = 이번 달 포함 최근 12개월
    const url = String(trendCalls[0]?.[0] ?? "");
    expect(url).toContain(`to=${monthKey(0)}`);
    expect(url).toContain(`from=${monthKey(11)}`);

    // 섹션 제목과 범례(카테고리 + 미분류)가 렌더된다
    expect(screen.getByRole("heading", { name: "지출 추이" })).toBeDefined();
    const legend = await screen.findByLabelText("지출 추이 범례");
    expect(within(legend).getByText("미분류")).toBeDefined();

    // §57.9: 같은 범위로 확정 수입을 1회 더 조회한다 (수입 스택 2개 | 지출 스택)
    const incomeCalls = fetchMock.mock.calls.filter((c) =>
      String(c[0]).includes("/dashboard/monthly-income"),
    );
    expect(incomeCalls.length).toBe(1);
    const incomeUrl = String(incomeCalls[0]?.[0] ?? "");
    expect(incomeUrl).toContain(`to=${monthKey(0)}`);
    expect(incomeUrl).toContain(`from=${monthKey(11)}`);

    expect(within(legend).getByText("실수입")).toBeDefined();
    expect(within(legend).getByText("부가세통장")).toBeDefined();
    expect(within(legend).getByText("식비")).toBeDefined();
    // 미확정 달은 수입 막대를 0 으로 채우지 않는다고 화면에 적는다
    expect(screen.getByText(/수입 막대\(실수입\+부가세통장\)는 확정된 1개월만 표시합니다/)).toBeDefined();
  });

  it("수입 조회가 실패해도 지출 추이는 그려진다 (§57.8 폴다운)", async () => {
    stubFetch((path) =>
      path.includes("/dashboard/monthly-income") ? apiResponse(null, false, 500) : route(path),
    );
    render(<DashboardPage onLogout={() => {}} />);

    const legend = await screen.findByLabelText("지출 추이 범례");
    expect(within(legend).getByText("식비")).toBeDefined();
    // 수입 데이터가 없으면 수입 범례/막대를 만들지 않는다 — 0 원 막대를 지어내지 않는다.
    expect(within(legend).queryByText("실수입")).toBeNull();
    expect(within(legend).queryByText("부가세통장")).toBeNull();
  });
  it("카드별 본인·가족 사용 내역 차트가 렌더된다", async () => {
    stubFetch(route);
    render(<DashboardPage onLogout={() => {}} />);

    await screen.findByRole("heading", { name: "카드별 본인·가족 사용 내역" });
    // 차트 영역은 이름만 갖는다 — 합계는 아래 화면 텍스트가 읽는다(중복 낭독 방지).
    expect(screen.getByRole("img", { name: /카드별 본인·가족 사용 내역/ })).toBeDefined();
    // 범례에 카드사·관계 조합이 노출된다(형식: "현대카드 · 본인")
    expect(screen.getByText((content) => content.includes("현대카드") && content.includes("본인"))).toBeDefined();
    expect(screen.getByText((content) => content.includes("현대카드") && content.includes("가족"))).toBeDefined();
    expect(screen.getByText((content) => content.includes("삼성카드") && content.includes("본인"))).toBeDefined();
  });

  it("카드 조회 범위의 합계를 화면에 보여 준다 (§136 후속)", async () => {
    stubFetch(route);
    render(<DashboardPage onLogout={() => {}} />);

    const label = await screen.findByText("조회 범위 합계");
    // 100,000(현대 본인) + 80,000(현대 가족) + 50,000(삼성 본인)
    const line = label.parentElement as HTMLElement;
    expect(line.textContent).toContain("총 230,000원");
    expect(line.textContent).toContain("본인 150,000원");
    expect(line.textContent).toContain("가족 80,000원");
  });

});
