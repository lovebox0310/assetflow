-- card_statements 에 명세서에서 파싱된 거래 행 수를 저장한다.
-- 이번 달부터 채워지면 다음 달에 명세서 커버리지의 중간 누락을 건수로 대조할 수 있다.
-- 기존 행은 NULL 로 둔다(모르는 값 — 백필하지 않는다).

ALTER TABLE card_statements
    ADD COLUMN IF NOT EXISTS row_count INT;
