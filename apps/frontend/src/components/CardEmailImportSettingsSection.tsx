import { useCallback, useEffect, useState } from "react";
import { Alert, Button, Card, Form, Input, Radio, Space, Switch, Typography } from "antd";
import {
  deleteCardEmailImportSettings,
  getCardEmailImportSettings,
  runCardEmailImport,
  saveCardEmailImportSettings,
  type CardEmailImportSettings,
  type CardEmailImportSettingsInput,
} from "../api/cardEmailImportApi";
import { StateBlock, type SurfaceStatus } from "./StateBlock";
import { ApiError } from "../api/client";

const COMPANY_HYUNDAI = "hyundaicard";
const COMPANY_SAMSUNG = "samsungcard";

/** §63 현대카드, §68 삼성카드 — 카드사별로 설정 행이 따로 저장된다. */
const COMPANIES = [
  { value: COMPANY_HYUNDAI, label: "현대카드" },
  { value: COMPANY_SAMSUNG, label: "삼성카드" },
];

/** 접힌 비밀번호 입력칸의 id — 토글 버튼의 aria-controls 대상. */
const CREDENTIAL_FIELDS_ID = "card-email-import-credentials";

/**
 * §63/§68 카드 이메일 명세서 자동 수집 설정 섹션.
 *
 * 카드사마다 발신자·명세서 형식이 다르지만 Gmail 계정과 보안메일 비밀번호는
 * 공유할 수 있어, 카드사를 바꾸면 해당 카드사의 설정을 따로 불러온다.
 *
 * 최초 등록에만 필요한 자격증명(주소·비밀번호 2개)은 등록 후에는 접어 두고,
 * "이메일·비밀번호 변경"을 눌렀을 때만 펼친다. GET 응답에는 비밀번호가 없으므로
 * 저장 여부는 "저장됨"으로만 표시한다.
 */
export function CardEmailImportSettingsSection() {
  const [cardCompany, setCardCompany] = useState<string>(COMPANY_HYUNDAI);
  const [settings, setSettings] = useState<CardEmailImportSettings | null>(null);
  const [status, setStatus] = useState<SurfaceStatus>("loading");
  const [errorText, setErrorText] = useState("");
  const [saving, setSaving] = useState(false);
  const [running, setRunning] = useState(false);
  const [editingCredentials, setEditingCredentials] = useState(false);
  const [message, setMessage] = useState<{ type: "success" | "error"; text: string } | null>(null);
  const [form] = Form.useForm<CardEmailImportSettingsInput>();

  const companyLabel = cardCompany === COMPANY_SAMSUNG ? "삼성카드" : "현대카드";
  const hasSavedSettings = settings !== null;
  const collapsed = hasSavedSettings && !editingCredentials;

  const emptyForm = useCallback(() => {
    form.resetFields();
    form.setFieldsValue({
      enabled: false,
      emailProvider: "gmail",
      emailAddress: "",
      emailPassword: "",
      vestmailPassword: "",
    });
  }, [form]);

  const load = useCallback(() => {
    setStatus("loading");
    setErrorText("");
    setMessage(null);
    getCardEmailImportSettings(cardCompany)
      .then((data) => {
        setSettings(data);
        form.setFieldsValue({
          enabled: data.enabled,
          emailProvider: data.emailProvider,
          emailAddress: data.emailAddress,
          emailPassword: "",
          vestmailPassword: "",
        });
        setStatus("ready");
      })
      .catch((e: unknown) => {
        // 설정이 없으면 404 — 이건 정상 상태로 처리하고 폼을 비운다.
        if (e instanceof ApiError && e.code === "NOT_FOUND") {
          setSettings(null);
          emptyForm();
          setStatus("ready");
          return;
        }
        setStatus("error");
        setErrorText(e instanceof Error ? e.message : "설정을 불러오지 못했습니다.");
      });
  }, [form, cardCompany, emptyForm]);

  useEffect(() => {
    void load();
  }, [load]);

  const handleCompanyChange = (value: string) => {
    setCardCompany(value);
    setSettings(null);
    setEditingCredentials(false);
  };

  const handleSave = async () => {
    const raw = await form.validateFields();
    // 접힌 상태에서는 비밀번호 Form.Item 이 언마운트되어 키가 빠질 수 있다.
    // 빈 문자열로 채우면 백엔드가 기존 암호문을 유지한다(컨트롤러 계약).
    const values: CardEmailImportSettingsInput = {
      enabled: raw.enabled ?? false,
      emailProvider: raw.emailProvider ?? "gmail",
      emailAddress: raw.emailAddress,
      emailPassword: raw.emailPassword ?? "",
      vestmailPassword: raw.vestmailPassword ?? "",
    };
    setSaving(true);
    setMessage(null);
    try {
      const saved = await saveCardEmailImportSettings(cardCompany, values);
      setSettings(saved);
      setEditingCredentials(false);
      setMessage({ type: "success", text: `${companyLabel} 자동 수집 설정을 저장했습니다.` });
      form.setFieldsValue({ emailPassword: "", vestmailPassword: "" });
    } catch (e: unknown) {
      setMessage({ type: "error", text: e instanceof Error ? e.message : "저장에 실패했습니다." });
    } finally {
      setSaving(false);
    }
  };

  const handleDelete = async () => {
    setSaving(true);
    setMessage(null);
    try {
      await deleteCardEmailImportSettings(cardCompany);
      setSettings(null);
      setEditingCredentials(false);
      emptyForm();
      setMessage({ type: "success", text: "자동 수집 설정을 삭제했습니다." });
    } catch (e: unknown) {
      setMessage({ type: "error", text: e instanceof Error ? e.message : "삭제에 실패했습니다." });
    } finally {
      setSaving(false);
    }
  };

  const handleCancelCredentialEdit = () => {
    form.setFieldsValue({
      emailAddress: settings?.emailAddress ?? "",
      emailPassword: "",
      vestmailPassword: "",
    });
    setEditingCredentials(false);
  };

  const handleToggleCredentialEdit = () => {
    if (editingCredentials) {
      handleCancelCredentialEdit();
      return;
    }
    setEditingCredentials(true);
  };

  const handleRun = async () => {
    setRunning(true);
    setMessage(null);
    try {
      const count = await runCardEmailImport(cardCompany);
      setMessage({ type: "success", text: `${count}건의 거래 내역을 가져왔습니다.` });
      void load();
    } catch (e: unknown) {
      setMessage({ type: "error", text: e instanceof Error ? e.message : "수집에 실패했습니다." });
    } finally {
      setRunning(false);
    }
  };

  /*
   * D-07: 섹션 h2("카드 명세서 자동 수집")는 카드 밖 — 화면(CardExpensesPage)이
   * 다른 섹션과 같은 패턴으로 그린다. 컴포넌트는 카드 본문만 담당한다.
   */
  return (
    <Card>
      <StateBlock status={status} onRetry={load} errorText={errorText}>
        {message?.type === "success" && (
          <Alert type="success" showIcon message={message.text} style={{ marginBottom: 16 }} aria-live="polite" />
        )}
        {message?.type === "error" && (
          <Alert type="error" showIcon message={message.text} style={{ marginBottom: 16 }} aria-live="assertive" />
        )}

        <Radio.Group
          aria-label="카드사"
          value={cardCompany}
          onChange={(e) => handleCompanyChange(e.target.value)}
          options={COMPANIES}
          optionType="button"
          buttonStyle="solid"
          style={{ marginBottom: 16 }}
        />

        <Typography.Paragraph type="secondary" style={{ fontSize: 12, marginTop: -8 }}>
          {cardCompany === COMPANY_SAMSUNG
            ? "삼성카드는 「삼성카드이용상세내역서」 메일의 거래 표를 수집합니다. 이 메일은 정기 발송이 아니라 삼성카드 앱/홈페이지에서 기간을 지정해 요청할 때 옵니다. 새 내역서를 이메일로 신청하면 자동 반영됩니다."
            : "현대카드는 「개인카드명세서」 메일의 거래 표를 수집합니다."}
        </Typography.Paragraph>

        <Form form={form} layout="vertical" style={{ maxWidth: 480 }}>
          <Form.Item name="enabled" valuePropName="checked" style={{ marginBottom: 12 }}>
            <Switch aria-label="자동 수집 사용" checkedChildren="사용" unCheckedChildren="사용 안 함" />
          </Form.Item>

          <Form.Item name="emailProvider" hidden>
            <Input />
          </Form.Item>

          <Form.Item
            name="emailAddress"
            label="Gmail 주소"
            rules={[
              { required: true, message: "Gmail 주소를 입력하세요" },
              { type: "email", message: "올바른 이메일 주소를 입력하세요" },
            ]}
            extra={
              collapsed ? (
                <Typography.Text type="secondary" style={{ fontSize: 12 }}>
                  주소나 비밀번호를 바꾸려면 아래 「이메일·비밀번호 변경」을 누르세요.
                </Typography.Text>
              ) : hasSavedSettings ? (
                <Typography.Text type="secondary" style={{ fontSize: 12 }}>
                  Gmail 주소를 바꾸면 새 계정의 앱 비밀번호도 함께 입력하세요.
                </Typography.Text>
              ) : undefined
            }
          >
            <Input
              placeholder="example@gmail.com"
              autoComplete="email"
              readOnly={collapsed}
              variant={collapsed ? "borderless" : "outlined"}
            />
          </Form.Item>

          {hasSavedSettings && !editingCredentials && (
            <div style={{ marginBottom: 4 }}>
              <Typography.Text type="secondary" style={{ display: "block", fontSize: 12 }}>
                Gmail 앱 비밀번호: 저장됨
              </Typography.Text>
              <Typography.Text type="secondary" style={{ display: "block", fontSize: 12 }}>
                {companyLabel} 명세서 비밀번호: 저장됨
              </Typography.Text>
            </div>
          )}

          {hasSavedSettings && (
            <div style={{ marginBottom: 12 }}>
              <Button
                type="link"
                className="af-tap-sm"
                style={{ paddingInline: 0 }}
                aria-expanded={editingCredentials}
                aria-controls={CREDENTIAL_FIELDS_ID}
                onClick={handleToggleCredentialEdit}
              >
                {editingCredentials ? "변경 취소" : "이메일·비밀번호 변경"}
              </Button>
            </div>
          )}

          <div id={CREDENTIAL_FIELDS_ID}>
            {(!hasSavedSettings || editingCredentials) && (
              <>
                <Form.Item
                  name="emailPassword"
                  label="Gmail 앱 비밀번호"
                  preserve={false}
                  rules={[{ required: !hasSavedSettings, message: "Gmail 앱 비밀번호를 입력하세요" }]}
                  extra={
                    <Typography.Text type="secondary" style={{ fontSize: 12 }}>
                      Google 계정 보안 → 2단계 인증 → 앱 비밀번호에서 발급한 16자리 비밀번호를 입력하세요.
                      {hasSavedSettings ? " 바꾸지 않으려면 비워두세요." : ""}
                    </Typography.Text>
                  }
                >
                  <Input.Password placeholder="abcd efgh ijkl mnop" autoComplete="new-password" />
                </Form.Item>

                <Form.Item
                  name="vestmailPassword"
                  label={`${companyLabel} 명세서 비밀번호`}
                  preserve={false}
                  rules={[{ required: !hasSavedSettings, message: "명세서 비밀번호를 입력하세요" }]}
                  extra={
                    <Typography.Text type="secondary" style={{ fontSize: 12 }}>
                      보안메일을 열 때 사용하는 비밀번호(생년월일 6자리 또는 사업자등록번호 뒤 7자리)입니다.
                      {hasSavedSettings ? " 바꾸지 않으려면 비워두세요." : ""}
                    </Typography.Text>
                  }
                >
                  <Input.Password placeholder="생년월일 6자리" autoComplete="new-password" />
                </Form.Item>
              </>
            )}
          </div>

          {settings?.lastImportStatus && (
            <Typography.Paragraph type="secondary" style={{ fontSize: 12 }}>
              마지막 수집 상태: <b>{settings.lastImportStatus}</b>
            </Typography.Paragraph>
          )}

          <Space>
            <Button type="primary" loading={saving} onClick={() => void handleSave()}>
              저장
            </Button>
            {settings && (
              <>
                <Button loading={running} onClick={() => void handleRun()}>
                  지금 수집
                </Button>
                <Button danger loading={saving} onClick={() => void handleDelete()}>
                  삭제
                </Button>
              </>
            )}
          </Space>
        </Form>
      </StateBlock>
    </Card>
  );
}
