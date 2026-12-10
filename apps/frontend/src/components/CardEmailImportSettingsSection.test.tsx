import { afterEach, describe, expect, it, vi } from "vitest";
import { cleanup, fireEvent, render, screen, waitFor } from "@testing-library/react";
import { CardEmailImportSettingsSection } from "./CardEmailImportSettingsSection";
import { clearInflight } from "../api/client";

afterEach(() => {
  cleanup();
  clearInflight();
  vi.unstubAllGlobals();
});

function envelope(data: unknown): Response {
  return {
    ok: true,
    status: 200,
    json: async () => ({ code: "OK", message: "ok", data }),
  } as Response;
}

function errorEnvelope(status: number): Response {
  return {
    ok: false,
    status,
    json: async () => ({ code: "NOT_FOUND", message: "not found", details: "", timestamp: "" }),
  } as Response;
}

function stub(handler: (path: string, init?: RequestInit) => Response) {
  const fetchMock = vi.fn((input: RequestInfo | URL, init?: RequestInit) =>
    Promise.resolve(handler(String(input), init)),
  );
  vi.stubGlobal("fetch", fetchMock);
  return fetchMock;
}

const HYUNDAI_SETTINGS = {
  id: 1,
  enabled: true,
  cardCompany: "hyundaicard",
  emailProvider: "gmail",
  emailAddress: "user@example.com",
  lastImportStatus: null,
};

const SAMSUNG_SETTINGS = {
  id: 2,
  enabled: true,
  cardCompany: "samsungcard",
  emailProvider: "gmail",
  emailAddress: "user@example.com",
  lastImportStatus: null,
};

/** 등록된 설정이 있는(등록 후) 화면 — GET·PUT 모두 저장된 설정을 돌려준다. */
function stubEditMode(settings: typeof HYUNDAI_SETTINGS = HYUNDAI_SETTINGS) {
  return stub((path) =>
    path.includes("/card-email-import-settings/") ? envelope(settings) : errorEnvelope(404),
  );
}

describe("CardEmailImportSettingsSection", () => {
  it("설정이 없으면 빈 폼을 보여 준다", async () => {
    stub((path) => (path.includes("/card-email-import-settings/hyundaicard") ? errorEnvelope(404) : new Response()));
    render(<CardEmailImportSettingsSection />);

    await waitFor(() => expect(screen.getByLabelText("Gmail 주소")).toBeDefined());
    expect((screen.getByLabelText("Gmail 주소") as HTMLInputElement).value).toBe("");
  });

  it("저장 시 입력값이 PUT BODY로 전송된다", async () => {
    const fetchMock = stub((path, init) => {
      if (path.includes("/card-email-import-settings/hyundaicard") && init?.method === "PUT") {
        return envelope({
          id: 1,
          enabled: true,
          cardCompany: "hyundaicard",
          emailProvider: "gmail",
          emailAddress: "user@example.com",
          lastImportStatus: null,
        });
      }
      return errorEnvelope(404);
    });

    render(<CardEmailImportSettingsSection />);
    await waitFor(() => expect(screen.getByLabelText("Gmail 주소")).toBeDefined());

    fireEvent.change(screen.getByLabelText("Gmail 주소"), { target: { value: "user@example.com" } });
    fireEvent.change(screen.getByLabelText("Gmail 앱 비밀번호"), { target: { value: "app-pass" } });
    fireEvent.change(screen.getByLabelText("현대카드 명세서 비밀번호"), { target: { value: "760211" } });
    fireEvent.click(screen.getByRole("switch"));
    fireEvent.click(screen.getByRole("button", { name: "저장" }));

    await waitFor(() => expect(screen.getByText("현대카드 자동 수집 설정을 저장했습니다.")).toBeDefined());

    const putCall = fetchMock.mock.calls.find(([, init]) => init?.method === "PUT");
    expect(putCall).toBeDefined();
    const init = putCall![1];
    expect(init).toBeDefined();
    const body = JSON.parse(init!.body as string);
    expect(body).toMatchObject({
      enabled: true,
      emailProvider: "gmail",
      emailAddress: "user@example.com",
      emailPassword: "app-pass",
      vestmailPassword: "760211",
    });
  });

  it("삼성카드를 선택하면 삼성카드 설정을 따로 불러오고 저장한다 (§68)", async () => {
    const fetchMock = stub((path, init) => {
      if (path.includes("/card-email-import-settings/samsungcard") && init?.method === "PUT") {
        return envelope({
          id: 2,
          enabled: true,
          cardCompany: "samsungcard",
          emailProvider: "gmail",
          emailAddress: "user@example.com",
          lastImportStatus: null,
        });
      }
      return errorEnvelope(404);
    });

    render(<CardEmailImportSettingsSection />);
    await waitFor(() => expect(screen.getByLabelText("Gmail 주소")).toBeDefined());

    fireEvent.click(screen.getByRole("radio", { name: "삼성카드" }));

    await waitFor(() => expect(screen.getByLabelText("삼성카드 명세서 비밀번호")).toBeDefined());
    expect(
      fetchMock.mock.calls.some(([input]) =>
        String(input).includes("/card-email-import-settings/samsungcard"),
      ),
    ).toBe(true);

    fireEvent.change(screen.getByLabelText("Gmail 주소"), { target: { value: "user@example.com" } });
    fireEvent.change(screen.getByLabelText("Gmail 앱 비밀번호"), { target: { value: "app-pass" } });
    fireEvent.change(screen.getByLabelText("삼성카드 명세서 비밀번호"), { target: { value: "760211" } });
    fireEvent.click(screen.getByRole("switch"));
    fireEvent.click(screen.getByRole("button", { name: "저장" }));

    await waitFor(() => expect(screen.getByText("삼성카드 자동 수집 설정을 저장했습니다.")).toBeDefined());
    const putCall = fetchMock.mock.calls.find(
      ([input, init]) => init?.method === "PUT"
        && String(input).includes("/card-email-import-settings/samsungcard"),
    );
    expect(putCall).toBeDefined();
  });

  it("등록 후에는 비밀번호 입력칸을 접고 저장됨으로 보여 준다", async () => {
    stubEditMode();
    render(<CardEmailImportSettingsSection />);

    await waitFor(() => expect(screen.getByLabelText("Gmail 주소")).toBeDefined());
    const address = screen.getByLabelText("Gmail 주소") as HTMLInputElement;
    expect(address.value).toBe("user@example.com");
    expect(address.readOnly).toBe(true);

    expect(screen.queryByLabelText("Gmail 앱 비밀번호")).toBeNull();
    expect(screen.queryByLabelText("현대카드 명세서 비밀번호")).toBeNull();
    expect(screen.getByText("Gmail 앱 비밀번호: 저장됨")).toBeDefined();
    expect(screen.getByText("현대카드 명세서 비밀번호: 저장됨")).toBeDefined();

    const toggle = screen.getByRole("button", { name: "이메일·비밀번호 변경" });
    expect(toggle.getAttribute("aria-expanded")).toBe("false");
    expect(toggle.getAttribute("aria-controls")).toBe("card-email-import-credentials");
    expect(document.getElementById("card-email-import-credentials")).not.toBeNull();
  });

  it("접힌 채 저장하면 빈 비밀번호로 PUT해 기존 값을 유지한다", async () => {
    const fetchMock = stubEditMode();
    render(<CardEmailImportSettingsSection />);
    await waitFor(() => expect(screen.getByLabelText("Gmail 주소")).toBeDefined());

    fireEvent.click(screen.getByRole("button", { name: "저장" }));
    await waitFor(() => expect(screen.getByText("현대카드 자동 수집 설정을 저장했습니다.")).toBeDefined());

    const putCall = fetchMock.mock.calls.find(([, init]) => init?.method === "PUT");
    expect(putCall).toBeDefined();
    const body = JSON.parse(putCall![1]!.body as string);
    expect(body).toMatchObject({
      enabled: true,
      emailProvider: "gmail",
      emailAddress: "user@example.com",
      emailPassword: "",
      vestmailPassword: "",
    });
  });

  it("변경을 펼쳐 새 비밀번호를 저장하면 본문에 실리고 다시 접힌다", async () => {
    const fetchMock = stubEditMode();
    render(<CardEmailImportSettingsSection />);
    await waitFor(() => expect(screen.getByLabelText("Gmail 주소")).toBeDefined());

    fireEvent.click(screen.getByRole("button", { name: "이메일·비밀번호 변경" }));
    expect(
      screen.getByRole("button", { name: "변경 취소" }).getAttribute("aria-expanded"),
    ).toBe("true");

    fireEvent.change(screen.getByLabelText("Gmail 앱 비밀번호"), { target: { value: "new-app-pass" } });
    fireEvent.change(screen.getByLabelText("현대카드 명세서 비밀번호"), { target: { value: "880101" } });
    fireEvent.click(screen.getByRole("button", { name: "저장" }));

    await waitFor(() => expect(screen.getByText("현대카드 자동 수집 설정을 저장했습니다.")).toBeDefined());

    const putCall = fetchMock.mock.calls.find(([, init]) => init?.method === "PUT");
    expect(putCall).toBeDefined();
    const body = JSON.parse(putCall![1]!.body as string);
    expect(body.emailPassword).toBe("new-app-pass");
    expect(body.vestmailPassword).toBe("880101");

    await waitFor(() => expect(screen.queryByLabelText("Gmail 앱 비밀번호")).toBeNull());
    expect(
      screen.getByRole("button", { name: "이메일·비밀번호 변경" }).getAttribute("aria-expanded"),
    ).toBe("false");
  });

  it("변경 취소는 주소를 되돌리고 비밀번호를 비운 뒤 접는다", async () => {
    stubEditMode();
    render(<CardEmailImportSettingsSection />);
    await waitFor(() => expect(screen.getByLabelText("Gmail 주소")).toBeDefined());

    fireEvent.click(screen.getByRole("button", { name: "이메일·비밀번호 변경" }));
    fireEvent.change(screen.getByLabelText("Gmail 주소"), { target: { value: "other@example.com" } });
    fireEvent.change(screen.getByLabelText("Gmail 앱 비밀번호"), { target: { value: "typed" } });

    fireEvent.click(screen.getByRole("button", { name: "변경 취소" }));

    await waitFor(() => expect(screen.queryByLabelText("Gmail 앱 비밀번호")).toBeNull());
    const address = screen.getByLabelText("Gmail 주소") as HTMLInputElement;
    expect(address.value).toBe("user@example.com");
    expect(address.readOnly).toBe(true);
    expect(screen.getByRole("button", { name: "이메일·비밀번호 변경" })).toBeDefined();
  });

  it("카드사를 바꾸면 펼침 상태를 접는다", async () => {
    stub((path) => {
      if (path.includes("/card-email-import-settings/samsungcard")) return envelope(SAMSUNG_SETTINGS);
      if (path.includes("/card-email-import-settings/hyundaicard")) return envelope(HYUNDAI_SETTINGS);
      return errorEnvelope(404);
    });

    render(<CardEmailImportSettingsSection />);
    await waitFor(() => expect(screen.getByLabelText("Gmail 주소")).toBeDefined());

    fireEvent.click(screen.getByRole("button", { name: "이메일·비밀번호 변경" }));
    expect(screen.queryByLabelText("Gmail 앱 비밀번호")).not.toBeNull();

    fireEvent.click(screen.getByRole("radio", { name: "삼성카드" }));

    await waitFor(() => expect(screen.getByText("삼성카드 명세서 비밀번호: 저장됨")).toBeDefined());
    expect(screen.queryByLabelText("삼성카드 명세서 비밀번호")).toBeNull();
    expect(
      screen.getByRole("button", { name: "이메일·비밀번호 변경" }).getAttribute("aria-expanded"),
    ).toBe("false");
  });
});
