/**
 * 현대카드 VestMail 이메일 명세서에서 거래 내역을 추출한다.
 *
 * 사용법:
 *   node extract-hyundai.mjs <input.html> [--password=...] [--year=2026]
 *
 * 주의: 비밀번호는 환경변수 HYUNDAI_VESTMAIL_PASSWORD 또는 --password 로 전달.
 *       코드나 로그에 평문으로 남기지 않는다.
 */
import { chromium } from "playwright";
import { writeFileSync } from "fs";
import { resolve } from "path";

const args = process.argv.slice(2);
const inputFile = args.find((a) => !a.startsWith("--"));
const passwordArg = args.find((a) => a.startsWith("--password="));
const yearArg = args.find((a) => a.startsWith("--year="));

if (!inputFile) {
  console.error("Usage: node extract-hyundai.mjs <input.html> [--password=...] [--year=YYYY]");
  process.exit(1);
}

let password = passwordArg ? passwordArg.split("=")[1] : process.env.HYUNDAI_VESTMAIL_PASSWORD;
const year = yearArg ? yearArg.split("=")[1] : new Date().getFullYear().toString();

if (!password) {
  // 대화형 입력
  const { createInterface } = await import("readline");
  const rl = createInterface({ input: process.stdin, output: process.stdout });
  password = await new Promise((resolve) => {
    rl.question("VestMail password: ", (answer) => {
      rl.close();
      resolve(answer);
    });
  });
}

const inputPath = resolve(inputFile);
const fileUrl = "file://" + inputPath;

const browser = await chromium.launch({ headless: true });
const context = await browser.newContext({ locale: "ko-KR" });
const page = await context.newPage();

try {
  // 명세서 HTML 은 외부 이미지/CDN 을 참조한다. 외부 요청을 차단하고
  // networkidle 대신 domcontentloaded 로 기다려 30초 타임아웃을 막는다.
  await page.route("**/*", (route) => {
    const url = route.request().url();
    if (url.startsWith("file:") || url.startsWith("data:") || url.startsWith("blob:")) {
      return route.continue();
    }
    return route.abort();
  });
  await page.goto(fileUrl, { waitUntil: "domcontentloaded", timeout: 20000 });

  // 2026-12 신 형식: 비밀번호 입력(input[name="p2_temp"]) 없이 거래 테이블이
  // 그대로 노출된다. 구 형식(암호화 VestMail)에만 복호화 단계가 있다.
  const pwdTrigger = page.locator('input[name="p2_temp"]');
  if ((await pwdTrigger.count()) > 0) {
    await pwdTrigger.click();
    await page.locator('input#password').fill(password);
    await page.locator('input[alt="보안메일 확인"]').first().click();

    // 복호화 애니메이션 대기
    await page.waitForTimeout(3000);
  }

  const rows = await page.evaluate((targetYear) => {
    // MM.DD(구 형식) / MM/DD(신 형식) / YY.MM.DD(해외이용) 를 모두 받는다.
    const DATE_RE = /^(?:(\d{2,4})[.](\d{1,2})[.](\d{1,2})|(\d{1,2})[./](\d{1,2}))$/;
    const parseDate = (raw) => {
      const m = DATE_RE.exec((raw || "").trim());
      if (!m) return null;
      let y, month, day;
      if (m[1]) {
        const yy = parseInt(m[1], 10);
        y = m[1].length === 2 ? 2000 + yy : yy;
        month = parseInt(m[2], 10);
        day = parseInt(m[3], 10);
      } else {
        y = parseInt(targetYear, 10);
        month = parseInt(m[4], 10);
        day = parseInt(m[5], 10);
      }
      if (!month || !day) return null;
      return `${y}-${String(month).padStart(2, "0")}-${String(day).padStart(2, "0")}`;
    };
    const cellText = (el) => (el.innerText || "").replace(/\s+/g, " ").trim();
    const norm = (s) => (s || "").replace(/\s+/g, "");

    // 거래 테이블 선택: 중첩된 표 중 "직접 행(direct rows)"에 날짜가 가장 많은
    // 표를 고른다. 래퍼 표는 t.rows 가 비어 있어 제외되고, 해외이용 요약표(3건)
    // 보다 본문 표(90+3건)가 선택된다.
    const tables = Array.from(document.querySelectorAll("table"));
    const score = (t) => {
      let n = 0;
      for (const tr of Array.from(t.rows || [])) {
        const first = tr.querySelector("td,th");
        if (first && DATE_RE.test(cellText(first))) n++;
      }
      return n;
    };
    let targetTable = null;
    let best = 0;
    for (const t of tables) {
      const n = score(t);
      if (n > best) {
        best = n;
        targetTable = t;
      }
    }
    // 폴백: 날짜로 찾지 못하면 이용일/이용가맹점 헤더가 있는 첫 표(구 동작).
    if (!targetTable) {
      targetTable = tables.find((t) => {
        const s = norm(t.innerText);
        return s.includes("이용일") && s.includes("이용가맹점");
      });
    }
    if (!targetTable) return [];

    const trs = Array.from(targetTable.rows || []);
    if (trs.length === 0) return [];

    // 헤더 라벨 -> 컬럼 인덱스. 신 형식은 빈 td 구분자가 없고, 구 형식은
    // 빈 td 가 섞여 있어도 헤더 라벨의 실제 인덱스를 그대로 쓰면 둘 다 맞는다.
    const headerTr = trs.find((tr) => cellText(tr).includes("이용일")) || trs[0];
    const headerCells = Array.from(headerTr.querySelectorAll("td,th")).map(cellText);
    const findCol = (...labels) =>
      headerCells.findIndex((h) => labels.some((l) => norm(h).includes(l)));
    const iDate = findCol("이용일");
    const iCard = findCol("이용카드");
    const iMerchant = findCol("이용가맹점");
    const iAmount = findCol("이용금액", "결제원금");
    const iInstallment = findCol("할부");
    const mapped = iDate >= 0 && iMerchant >= 0 && iAmount >= 0;

    const results = [];
    for (const tr of trs) {
      if (tr === headerTr) continue;
      const cells = Array.from(tr.querySelectorAll("td,th")).map(cellText);
      if (cells.length === 0) continue;

      let rawDate, card, merchant, rawAmount, installmentText;
      if (mapped) {
        rawDate = cells[iDate];
        card = iCard >= 0 ? cells[iCard] : "";
        merchant = cells[iMerchant];
        rawAmount = cells[iAmount];
        installmentText = iInstallment >= 0 ? cells[iInstallment] : "";
      } else {
        // 구 형식: 컬럼 사이에 빈 td 가 삽입되어 짝수 인덱스가 실제 데이터.
        const data = cells.filter((_, i) => i % 2 === 0);
        [rawDate, card, merchant, rawAmount, installmentText] = data;
      }

      if (!rawDate || !merchant || !rawAmount) continue; // 소계/합계 행 제외
      const approvedAt = parseDate(rawDate);
      if (!approvedAt) continue;

      const amount = parseInt(rawAmount.replace(/[^0-9-]/g, ""), 10);
      if (Number.isNaN(amount)) continue;

      results.push({
        approvedAt,
        merchantName: merchant,
        grossAmount: amount,
        vat: 0,
        supplyExVat: amount,
        installmentCount: parseInt((installmentText || "0").replace(/[^0-9]/g, ""), 10) || 0,
        cardMasked: card || undefined,
        approvalNo: undefined,
      });
    }
    return results;
  }, year);

  const output = {
    source: "hyundaicard-email",
    extractedAt: new Date().toISOString(),
    count: rows.length,
    rows,
  };

  const outPath = inputPath.replace(/\.html$/i, "_extracted.json");
  writeFileSync(outPath, JSON.stringify(output, null, 2), "utf-8");
  console.log(JSON.stringify(output, null, 2));
} catch (err) {
  console.error("Extract failed:", err.message);
  process.exitCode = 1;
} finally {
  await browser.close();
}
