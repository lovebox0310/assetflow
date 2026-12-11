package com.assetflow.assets.card.email;

import jakarta.mail.BodyPart;
import jakarta.mail.Folder;
import jakarta.mail.Message;
import jakarta.mail.Multipart;
import jakarta.mail.Part;
import jakarta.mail.Session;
import jakarta.mail.Store;
import jakarta.mail.search.FromStringTerm;
import jakarta.mail.search.OrTerm;
import jakarta.mail.search.SearchTerm;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Properties;

/**
 * Gmail IMAP을 통해 카드사 VestMail 명세서 첨부를 다운로드한다 (§63, §68).
 *
 * <p>발신자로만 IMAP 검색한 뒤 제목은 Java 에서 필터링한다 — {@code SubjectTerm} 은
 * 한국어 인코딩("이용상세내역서", "개인카드명세서")에서 부분 문자열 매칭이 실패할 수
 * 있다(§63.7 에서 확인한 이슈).</p>
 *
 * <p>§135: 후보를 최신순 최대 N건 모은다. 예전에는 첫 일치 첨부 1건에서 return 해서,
 * 같은 첨부명을 쓰는 삼성 청구서가 도착하면 그보다 오래된 상세내역서를 영영 못
 * 집었다.</p>
 */
@Component
public class GmailImapAttachmentDownloader implements CardEmailAttachmentDownloader {

    @Override
    public Path download(String email, String password, Path workDir, MailCriteria criteria) throws Exception {
        List<CandidateAttachment> candidates = downloadCandidates(email, password, workDir, criteria, 1);
        return candidates.isEmpty() ? null : candidates.get(0).file();
    }

    @Override
    public List<CandidateAttachment> downloadCandidates(String email, String password, Path workDir,
                                                        MailCriteria criteria, int maxCandidates)
            throws Exception {
        int limit = maxCandidates <= 0 ? 1 : maxCandidates;
        List<CandidateAttachment> found = new ArrayList<>();

        Properties props = new Properties();
        props.setProperty("mail.store.protocol", "imaps");
        props.setProperty("mail.imaps.host", "imap.gmail.com");
        props.setProperty("mail.imaps.port", "993");
        Session session = Session.getInstance(props, null);

        try (Store store = session.getStore("imaps")) {
            store.connect("imap.gmail.com", email, password);
            Folder inbox = store.getFolder("INBOX");
            inbox.open(Folder.READ_ONLY);
            try {
                // 발신자 조건은 '|' 로 여러 개를 받을 수 있다(구·신 형식 동시 지원).
                String[] senders = criteria.sender().split("\\|");
                SearchTerm term = new FromStringTerm(senders[0].trim());
                for (int i = 1; i < senders.length; i++) {
                    String sender = senders[i].trim();
                    if (!sender.isEmpty()) {
                        term = new OrTerm(term, new FromStringTerm(sender));
                    }
                }
                Message[] messages = inbox.search(term);

                List<Message> sorted = new ArrayList<>();
                for (Message m : messages) {
                    if (m.getSentDate() == null) {
                        continue;
                    }
                    String subject = m.getSubject();
                    if (subject != null && subject.contains(criteria.subjectKeyword())) {
                        sorted.add(m);
                    }
                }
                sorted.sort(Comparator.comparing((Message m) -> sentInstant(m)).reversed());

                for (Message message : sorted) {
                    if (found.size() >= limit) {
                        break;
                    }
                    Object content = message.getContent();
                    if (!(content instanceof Multipart multipart)) {
                        continue;
                    }
                    for (int i = 0; i < multipart.getCount(); i++) {
                        BodyPart part = multipart.getBodyPart(i);
                        String disposition = part.getDisposition();
                        String fileName = part.getFileName();
                        if (fileName == null || !Part.ATTACHMENT.equalsIgnoreCase(disposition)) {
                            continue;
                        }
                        String lower = fileName.toLowerCase();
                        if (!lower.contains(criteria.attachmentContains().toLowerCase())
                                || !lower.endsWith(criteria.attachmentExtension())) {
                            continue;
                        }
                        // 후보마다 다른 파일명 — 같은 이름으로 덮어쓰면 이전 후보를 잃는다.
                        Path out = workDir.resolve(found.size() + "-" + criteria.outputFileName());
                        try (InputStream is = part.getInputStream()) {
                            Files.copy(is, out, StandardCopyOption.REPLACE_EXISTING);
                        }
                        found.add(new CandidateAttachment(out, message.getSubject(), sentInstant(message)));
                        break;
                    }
                }
            } finally {
                inbox.close(false);
            }
        }
        return found;
    }

    private static Instant sentInstant(Message message) {
        try {
            Date sent = message.getSentDate();
            return sent == null ? null : sent.toInstant();
        } catch (Exception e) {
            return null;
        }
    }
}
