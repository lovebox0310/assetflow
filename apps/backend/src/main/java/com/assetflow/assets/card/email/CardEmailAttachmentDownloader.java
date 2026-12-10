package com.assetflow.assets.card.email;

import java.nio.file.Path;

/**
 * 이메일 명세서 첨부 파일 다운로더 계약 (§63, §68).
 *
 * <p>구현체는 IMAP 등으로 메일을 수신하고, 지정된 카드사 명세서 첨부 파일을
 * {@code workDir}에 저장한 뒤 그 경로를 반환한다. 첨부가 없으면 {@code null}을
 * 반환한다.</p>
 *
 * <p>카드사마다 발신자·제목·첨부명이 다르므로 {@link MailCriteria} 를 **반드시**
 * 받는다. 조건을 무시하고 다른 카드사 첨부를 돌려주면 안 된다. 3-arg 메서드는
 * 현대카드용 하위 호환 편의 메서드다.</p>
 */
public interface CardEmailAttachmentDownloader {

    /** 카드사별 메일 검색 조건. */
    record MailCriteria(String sender, String subjectKeyword, String attachmentContains,
                        String attachmentExtension, String outputFileName) {

        public static MailCriteria hyundai() {
            // 2026-12부터 현대카드가 발신자/제목을 바꿨다:
            //   구: webmaster@hcs.com / "개인카드명세서 상세내역 메일 전송"
            //   신: admin@hyundaicard.com / "[현대카드] ... 이메일 명세서 입니다."
            // 두 형식을 모두 잡도록 발신자는 '|' 구분, 제목은 공통 키워드로 완화한다.
            return new MailCriteria("webmaster@hcs.com|hyundaicard.com", "명세서",
                    "hyundaicard", ".html", "hyundaicard.html");
        }

        public static MailCriteria samsung() {
            // §72: 정기 청구서('이용대금 명세서')도 첨부 HTML 에 이용기간·총액이 있어
            // 월별 카드 금액에 쓴다. 제목을 좁히지 않고 첨부 파일명으로 고른다 —
            // '이용상세내역서'와 '이용대금 명세서'가 같은 첨부명을 쓴다.
            return new MailCriteria("samsungcard.com", "삼성카드",
                    "samsungcard_detail", ".html", "samsungcard_detail.html");
        }
    }

    /**
     * @param email 이메일 주소
     * @param password 이메일 계정 비밀번호(IMAP 앱 비밀번호 등)
     * @param workDir 첨부 파일을 저장할 임시 디렉토리
     * @param criteria 카드사별 검색 조건
     * @return 저장된 첨부 파일 경로, 없으면 null
     */
    Path download(String email, String password, Path workDir, MailCriteria criteria) throws Exception;

    /** 현대카드 기본 조건으로 다운로드한다. */
    default Path download(String email, String password, Path workDir) throws Exception {
        return download(email, password, workDir, MailCriteria.hyundai());
    }
}
