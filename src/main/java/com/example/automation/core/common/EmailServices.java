package com.example.automation.core.common;

import com.example.automation.core.helper.LogHelper;
import com.example.automation.core.helper.ParameterHelper;
import com.example.automation.core.helper.StringUtils;
import org.testng.Assert;

import jakarta.mail.*;
import jakarta.mail.internet.MimeMultipart;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class EmailServices {
    private static final LogHelper logger = LogHelper.getInstance();
    private static final String FOUND = "found: ";
    private static final String INBOX = "INBOX";

    /**
     * This method is to override the email password to app password
     * The email password is not work anymore, but it is appear on alot of test data
     *
     * @param username
     * @param password
     * @return
     */
    private String getAppPassword(String username, String password) {
        Properties profileProperties = ParameterHelper.getProperties();
        String IMAP_Email = profileProperties.getProperty("IMAP_EMAIL");
        String IMAP_Password = profileProperties.getProperty("IMAP_PASSWORD");
        if (Objects.equals(IMAP_Email, username) && IMAP_Password != null && !IMAP_Password.isEmpty()) {
            return IMAP_Password;
        }
        return password;
    }

    private Session createSession() {
        Properties properties = new Properties();
        String host = "imap.gmail.com";
        String port = "993";

        // server setting
        properties.put("mail.imap.host", host);
        properties.put("mail.imap.port", port);

        // SSL setting
        properties.setProperty("mail.imap.socketFactory.class",
                "javax.net.ssl.SSLSocketFactory");
        properties.setProperty("mail.imap.socketFactory.fallback", "false");
        properties.setProperty("mail.imap.socketFactory.port", port);

        return Session.getDefaultInstance(properties);
    }

    public void Pop3(String email, String pass) {
        // 1. Setup properties for the mail session.
        Properties props = new Properties();
        props.put("mail.pop3.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
        props.put("mail.pop3.socketFactory.fallback", "false");
        props.put("mail.pop3.socketFactory.port", "995");
        props.put("mail.pop3.port", "995");
        props.put("mail.pop3.host", "pop.gmail.com");
        props.put("mail.pop3.user", email);
        props.put("mail.store.protocol", "pop3");
        props.put("mail.pop3.ssl.protocols", "TLSv1.2");

        // 2. Creates a jakarta.mail.Authenticator object.
        Authenticator auth = new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(email, pass);
            }
        };

        // 3. Creating mail session.
        Session session = Session.getDefaultInstance(props, auth);

        // 4. Get the POP3 store provider and connect to the store.
        Store store = null;
        try {
            store = session.getStore("pop3");
            store.connect("pop.gmail.com", email, pass);
        } catch (MessagingException e) {
            logger.error(e.toString());
        }

        // 5. Get folder and open the INBOX folder in the store.
        Folder inbox = null;
        try {
            if (store != null) {
                inbox = store.getFolder(INBOX);
                inbox.open(Folder.READ_ONLY);
            }
        } catch (MessagingException e) {
            logger.error(e.toString());
        }

        // 6. Retrieve the messages from the folder.
        Message[] messages = new Message[0];
        try {
            if (inbox != null) {
                messages = inbox.getMessages();
            }
        } catch (MessagingException e) {
            logger.error(e.toString());
        }
        for (Message message : messages) {
            try {
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                message.writeTo(outputStream);
                logger.info(outputStream.toString());
            } catch (IOException e) {
                logger.error(e.toString());
            } catch (MessagingException e) {
                logger.error(e.toString());
            }
        }

        // 7. Close folder and close store.
        try {
            if (inbox != null) {
                inbox.close(false);
            }
            if (store != null) {
                store.close();
            }
        } catch (MessagingException e) {
            logger.error(e.toString());
        }
    }

    public List<String> getEmailsBySubject(String userName,
                                           String password, final String keyword) {
        password = getAppPassword(userName, password);
        Session sessionGet = createSession();
        List<String> contents = new ArrayList<>();
        try {
            // connects to the message store
            //using imap
            Store store = sessionGet.getStore("imap");
            store.connect(userName, password);

            // opens the inbox folder
            Folder folderInbox = store.getFolder(INBOX);
            folderInbox.open(Folder.READ_ONLY);

            // performs search through the folder
            int total = folderInbox.getMessageCount();
            Message[] foundMessages = folderInbox.getMessages(Math.max(1, total - 50), total);

            for (int i = 0; i < foundMessages.length; i++) {
                Message message = foundMessages[i];
                String subject = message.getSubject();
                if (subject == null) {
                    continue;
                }
                List<String> mailSubjects = StringUtils.convertToList(keyword, "\\|");
                for (String mailSubject : mailSubjects) {
                    if (subject.contains(mailSubject)) {
                        logger.info("Found message #" + i + ": " + subject);
                        logger.info("Subject: " + subject);
                        logger.info("From: " + message.getFrom()[0]);
                        String messageText = getTextFromMessage(message);
                        contents.add(messageText);
                    }
                }

            }

            // disconnect
            folderInbox.close(false);
            store.close();
        } catch (NoSuchProviderException ex) {
            logger.info("No provider.");
            logger.error(ex.toString());
        } catch (MessagingException ex) {
            logger.info("Could not connect to the message store.");
            logger.error(ex.toString());
        } catch (IOException e) {
            logger.error(e.toString());
        }
        return contents;
    }

    public void deleteEmailsBySubject(String userName, String password, String subjectToDelete) {
        logger.info("Delete all emails with the title: " + subjectToDelete);
        password = getAppPassword(userName, password);
        Session sessionDelete = createSession();
        try {
            // connects to the message store
            Store store = sessionDelete.getStore("imap");
            store.connect(userName, password);

            // opens the inbox folder
            Folder folderInbox = store.getFolder(INBOX);
            folderInbox.open(Folder.READ_WRITE);

            // fetches 50 recent messages from server
            int total = folderInbox.getMessageCount();

            Message[] arrayMessages = folderInbox.getMessages(Math.max(1, total - 50), total);

            for (Message message : arrayMessages) {
                String subject = message.getSubject();
                if (subject == null) {
                    continue;
                }

                List<String> mailSubjects = StringUtils.convertToList(subjectToDelete, "\\|");

                for (String mailSubject : mailSubjects) {
                    if (subject.contains(mailSubject)) {
                        message.setFlag(Flags.Flag.DELETED, true);
                        logger.info("Marked DELETE for message: " + subject);
                    }
                }
            }

            // expunges the folder to remove messages which are marked deleted
            folderInbox.close(true);

            // disconnect
            store.close();
        } catch (NoSuchProviderException ex) {
            logger.info("No provider.");
            logger.error(ex.toString());
        } catch (MessagingException ex) {
            logger.info("Could not connect to the message store.");
            logger.error(ex.toString());
        }
    }

    private String getTextFromMessage(Message message) throws MessagingException, IOException {
        String result = "";
        if (message.isMimeType("text/plain")) {
            result = message.getContent().toString();
        } else if (message.isMimeType("multipart/*")) {
            MimeMultipart mimeMultipart = (MimeMultipart) message.getContent();
            result = getTextFromMimeMultipart(mimeMultipart);
        } else if (message.isMimeType("text/html")) {
            result = message.getContent().toString();
        } else {
            logger.info("Not handled yet mime type");
            result = message.getContent().toString();
        }
        return result;
    }

    private String getTextFromMimeMultipart(MimeMultipart mimeMultipart) throws MessagingException, IOException {
        StringBuilder result = new StringBuilder();
        int count = mimeMultipart.getCount();
        for (int i = 0; i < count; i++) {
            BodyPart bodyPart = mimeMultipart.getBodyPart(i);
            if (bodyPart.isMimeType("text/plain")) {
                result.append("\n").append(bodyPart.getContent());
            } else if (bodyPart.isMimeType("text/html")) {
                result.append("\n").append((String) bodyPart.getContent());
            } else if (bodyPart.getContent() instanceof MimeMultipart) {
                result.append(getTextFromMimeMultipart((MimeMultipart) bodyPart.getContent()));
            }
        }
        return result.toString();
    }

    public boolean isEmailExist(String username, String password, String keyword) {
        return !getEmailsBySubject(username, password, keyword).isEmpty();
    }

    public List<String> getEmailsBySubject(String username, String password, String keyword, int timeout) {
        boolean mailExist = false;
        List<String> emails = null;
        long startTime = System.currentTimeMillis();
        long elapsedTime = 0;

        while (elapsedTime < timeout * 1000) {
            emails = getEmailsBySubject(username, password, keyword);
            if (!emails.isEmpty()) {
                mailExist = true;
                logger.info("Found email: {}", keyword);
                break;
            }

            // Add a sleep interval to avoid consuming too many resources
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            elapsedTime = System.currentTimeMillis() - startTime;
        }

        if (!mailExist) {
            logger.info("Not found any email with title '{}' after {} seconds", keyword, timeout);
        }
        return emails;
    }

    public String getUrlFromEmailContent(String content) {
        boolean flag = false;
        String url = null;
        Pattern linkPattern = Pattern.compile("(https?:\\/\\/[^ ]*)");
        for (String line : content.split("\n")) {
            line = line.trim();
            Matcher lineMatcher = linkPattern.matcher(line);
            while (lineMatcher.find()) {
                logger.info(FOUND + lineMatcher.group(1));
                url = lineMatcher.group(1);
                flag = true;
            }
            if (flag) {
                break;
            }
        }
        return url;
    }

    public List<String> getListUrlFromEmailContent(String content) {
        List<String> listUrl = new ArrayList<>();
        Pattern linkPattern = Pattern.compile("<[^>]+href=\"(.*?)\"[^>]*>");
        for (String line : content.split("\n")) {
            line = line.trim();
            Matcher lineMatcher = linkPattern.matcher(line);
            while (lineMatcher.find()) {
                logger.info(FOUND + lineMatcher.group(1));
                listUrl.add(lineMatcher.group(1));
            }
        }
        return listUrl;
    }

    public String getUrlFromEmailContentDigitalForm(String content, String btnTitle) {
        String url = "";
        Pattern linkPattern = Pattern.compile("<[^>]+href=\"(.*?)\"[^>]*>");
        for (String line : content.split("\n")) {
            line = line.trim();
            if (line.contains(btnTitle)) {
                Matcher lineMatcher = linkPattern.matcher(line);
                while (lineMatcher.find()) {
                    logger.info(FOUND + lineMatcher.group(1));
                    url = lineMatcher.group(1);
                }
            }
        }
        return url;
    }

    /**
     * Extracts the verification code from the provided content based on the specified pattern.
     *
     * @param content       The content string from which to extract the code.
     * @param patternString The regex pattern for the code extraction.
     * @return The extracted verification code.
     */
    private String getVerificationCode(String content, String patternString) {
        String verificationCode = "";
        Pattern pattern = Pattern.compile(patternString);
        Matcher matcher = pattern.matcher(content);

        if (matcher.find()) {
            verificationCode = matcher.group(1);
        } else {
            Assert.fail("Verification Code not found.");
        }
        return verificationCode;
    }

    /**
     * Extracts the verification code from B2C related content.
     *
     * @param content The content string from which to extract the B2C verification code.
     * @return The extracted verification code.
     */
    public String getVerificationCodeB2C(String content) {
        return getVerificationCode(content, "\\b(\\d{6})\\b");
    }

    /**
     * Extracts a verification code from content in the form "verification code: 123456".
     *
     * @param content The content string from which to extract the verification code.
     * @return The extracted verification code.
     */
    public String getLabeledVerificationCode(String content) {
        return getVerificationCode(content, "verification code:\\s+(\\d+)");
    }


    public void verifyEmailContainText(String actualEmail, String expectedEmailContent) {
        Assert.assertTrue(actualEmail.contains(expectedEmailContent));
    }
}
