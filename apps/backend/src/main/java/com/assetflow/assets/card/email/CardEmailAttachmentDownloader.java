package com.assetflow.assets.card.email;

import java.nio.file.Path;
import java.time.Instant;
import java.util.List;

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
 *
 * <p>삼성카드는 '이용대금 명세서'(청구서)와 '이용상세내역서'(거래내역)가 <b>같은
 * 첨부명</b>을 쓴다. 최신 1건만 받으면 청구서가 도착한 뒤로는 상세내역서를 영원히
 * 놓친다(§135). 그래서 {@link #downloadCandidates} 로 최신순 후보 N건을 받아
 * 호출자가 골라 쓰게 한다.</p>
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
     * 이메일에서 찾은 첨부 후보 1건.
     *
     * @param file       workDir 에 저장된 첨부 파일 경로
     * @param subject    메일 제목(원문). 로깅 전 반드시 마스킹한다
     * @param receivedAt 메일 수신(발신) 시각. 알 수 없으면 null
     */
    record CandidateAttachment(Path file, String subject, Instant receivedAt) {}

    /**
     * @param email 이메일 주소
     * @param password 이메일 계정 비밀번호(IMAP 앱 비밀번호 등)
     * @param workDir 첨부 파일을 저장할 임시 디렉토리
     * @param criteria 카드사별 검색 조건
     * @return 저장된 첨부 파일 경로, 없으면 null
     */
    Path download(String email, String password, Path workDir, MailCriteria criteria) throws Exception;

    /**
     * 일치하는 첨부 후보를 <b>최신순</b>으로 최대 {@code maxCandidates}건 돌려준다.
     *
     * <p>기본 구현은 {@link #download} 한 건을 감싼다 — 기존 구현체(현대카드 경로)는
     * 이 메서드를 몰라도 그대로 동작한다. 여러 건을 돌려주는 구현체는 후보마다
     * 다른 파일명으로 저장해야 한다.</p>
     */
    default List<CandidateAttachment> downloadCandidates(String email, String password, Path workDir,
                                                         MailCriteria criteria, int maxCandidates)
            throws Exception {
        Path single = download(email, password, workDir, criteria);
        if (single == null) {
            return List.of();
        }
        return List.of(new CandidateAttachment(single, null, null));
    }

    /** 현대카드 기본 조건으로 다운로드한다. */
    default Path download(String email, String password, Path workDir) throws Exception {
        return download(email, password, workDir, MailCriteria.hyundai());
    }
}
