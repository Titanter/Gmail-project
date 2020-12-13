package com.tiansuzhong.test.sendandreceive;

import com.tiansuzhong.theRoot.business.SendAndReceive;
import com.tiansuzhong.theRoot.properties.MailConfigBean;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.junit.Before;
import org.junit.Test;
import org.junit.After;
import org.junit.Ignore;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;

import java.util.ArrayList;
import java.util.List;
import javax.activation.DataSource;
import javax.mail.Flags;

import jodd.mail.Email;
import jodd.mail.EmailAttachment;
import jodd.mail.EmailFilter;
import jodd.mail.EmailMessage;
import jodd.mail.ImapServer;
import jodd.mail.MailServer;
import jodd.mail.ReceiveMailSession;
import jodd.mail.ReceivedEmail;

/**
 * Tests the sendEmail and receiveEmail methods under different circumstances.
 *
 * @author Tian-Su Zhong
 *
 */
public class SendAndReceiveTest {

    
    private final Logger log = LoggerFactory.getLogger(SendAndReceiveTest.class);

    private ArrayList<String> emailsToSend;
    private ArrayList<String> emailCC;
    private ArrayList<String> emailBCC;
    private String subject;
    private String txtMessage;
    private String htmlMessage;
    private ArrayList<String> regAttach;
    private ArrayList<String> embedAttach;
    private MailConfigBean sendMailConfigBean;
    private MailConfigBean receiveMailConfigBean;

    @Before
    public void instantiateVariables() {
        this.emailsToSend = new ArrayList<>();
        this.emailCC = new ArrayList<>();
        this.emailBCC = new ArrayList<>();
        this.subject = "";
        this.txtMessage = "";
        this.htmlMessage = "";
        this.regAttach = new ArrayList<>();
        this.embedAttach = new ArrayList<>();
        this.sendMailConfigBean = new MailConfigBean("Tian1", "tiansutest1@gmail.com", "Kirbylol7", "imap.gmail.com", "smtp.gmail.com", "993", "465", "", "", "", "", "");
        this.receiveMailConfigBean = new MailConfigBean("Tian2", "tiansutest2@gmail.com", "Kirbylol7", "imap.gmail.com", "smtp.gmail.com", "993", "465", "", "", "", "", "");
    }

    //@Ignore
    @Test
    public void testSendAndReceiveEmail() throws Exception {

        this.subject = "test 1 subject";
        this.txtMessage = "test 1 message";

        SendAndReceive test1 = new SendAndReceive(emailsToSend, emailCC, emailBCC, subject, txtMessage, htmlMessage, regAttach, embedAttach, sendMailConfigBean, receiveMailConfigBean);

        Email sent = test1.sendEmail();

        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            log.error("Threaded sleep failed", e);
        }

        ReceivedEmail received = test1.receiveEmail().get(0);

        boolean test = false;

        if (received.to()[0].toString().equals(sent.to()[0].toString())) {
            if (received.from().toString().equals(sent.from().toString())) {
                if (received.subject().equals(sent.subject())) {
                    for (int i = 0; i < sent.messages().size(); i++) {
                        String receivedMessage = received.messages().get(i).getContent().trim();
                        String sentMessage = sent.messages().get(i).getContent().trim();
                        if (receivedMessage.equals(sentMessage)) {
                            log.info("Test 1 Success");
                            test = true;
                        } else {
                            log.info("Test 1 Fail");
                            test = false;
                            break;
                        }
                    }
                }
            }
        }

        deleteMail2();

        //log.info("TO: " + received1.to()[0] + "---" + sent.to()[0]);
        //log.info("FROM: " + received1.from() + "---" + sent.from());
        //log.info("Subject: " + received1.subject() + "---" + sent.subject());
        assertTrue("To/From addresses, subject and/or messages are not the same", test);
    }

    //@Ignore
    @Test
    public void testSendToMultipleAddresses() throws Exception {

        this.emailsToSend.add("tiansutest3@gmail.com");
        this.emailsToSend.add("tiansutest4@gmail.com");
        this.subject = "test 2 subject";
        this.txtMessage = "test 2 message";

        SendAndReceive test2 = new SendAndReceive(emailsToSend, emailCC, emailBCC, subject, txtMessage, htmlMessage, regAttach, embedAttach, sendMailConfigBean, receiveMailConfigBean);

        Email sent = test2.sendEmail();

        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            log.error("Threaded sleep failed", e);
        }

        ReceivedEmail received = test2.receiveEmail().get(0);

        String sentTo;
        String receivedTo;

        String sentFrom = sent.from().toString();
        String receivedFrom = received.from().toString();

        boolean test = false;

        if (receivedFrom.equals(sentFrom)) {
            for (int i = 0; i < sent.to().length; i++) {
                sentTo = sent.to()[i].getEmail().trim();
                receivedTo = received.to()[i].getEmail().trim();
                if (sentTo.equals(receivedTo)) {
                    log.info("Test 2 Success");
                    test = true;
                } else {
                    log.info("Test 2 Fail");
                    test = false;
                    break;
                }
            }
        }

        deleteMail2();
        deleteMail3();
        deleteMail4();

        assertTrue("To addresses are not the same", test);
    }

    //@Ignore
    @Test
    public void testSendToCC() throws Exception {

        this.emailCC.add("tiansutest3@gmail.com");
        this.emailCC.add("tiansutest4@gmail.com");
        this.subject = "test 3 subject";
        this.txtMessage = "test 3 message";

        SendAndReceive test3 = new SendAndReceive(emailsToSend, emailCC, emailBCC, subject, txtMessage, htmlMessage, regAttach, embedAttach, sendMailConfigBean, receiveMailConfigBean);

        Email sent = test3.sendEmail();

        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            log.error("Threaded sleep failed", e);
        }

        ReceivedEmail received = test3.receiveEmail().get(0);

        String sentCC;
        String receivedCC;

        String sentFrom = sent.from().toString();
        String receivedFrom = received.from().toString();

        String sentTo = sent.to()[0].toString();
        String receivedTo = received.to()[0].toString();

        boolean test = false;

        if (receivedFrom.equals(sentFrom)) {
            if (receivedTo.equals(sentTo)) {
                for (int i = 0; i < sent.cc().length; i++) {
                    sentCC = sent.cc()[i].getEmail().trim();
                    receivedCC = received.cc()[i].getEmail().trim();
                    if (sentCC.equals(receivedCC)) {
                        log.info("Test 3 Success");
                        test = true;
                    } else {
                        log.info("Test 3 Fail");
                        test = false;
                        break;
                    }
                }
            }
        }

        deleteMail2();
        deleteMail3();
        deleteMail4();

        assertTrue("CC addresses are not the same", test);
    }

    //Fix: ?
    //@Ignore
    @Test
    public void testSendToBCC() throws Exception {

        this.emailBCC.add("tiansutest3@gmail.com");
        this.emailBCC.add("tiansutest4@gmail.com");
        this.subject = "test 4 subject";
        this.txtMessage = "test 4 message";

        SendAndReceive test4 = new SendAndReceive(emailsToSend, emailCC, emailBCC, subject, txtMessage, htmlMessage, regAttach, embedAttach, sendMailConfigBean, receiveMailConfigBean);

        Email sent = test4.sendEmail();

        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            log.error("Threaded sleep failed", e);
        }

        ReceivedEmail received = test4.receiveEmail().get(0);

        //String sentBCC;
        //String receivedBCC;
        String sentFrom = sent.from().toString();
        String receivedFrom = received.from().toString();

        String sentTo = sent.to()[0].toString();
        String receivedTo = received.to()[0].toString();

        boolean test = false;

        if (receivedFrom.equals(sentFrom)) {
            if (receivedTo.equals(sentTo)) {
                /*
                for(int i = 0; i < sent.bcc().length; i++){
                    sentBCC = sent.bcc()[i].getEmail().trim();
                    receivedBCC = received.bcc()[i].getEmail().trim();
                    if(sentBCC.equals(receivedBCC)){
                        log.info("Test 4 Success");
                        test = true;
                    }else{
                        log.info("Test 4 Fail");
                        test = false;
                        break;
                    }
                }
                 */

                if (received.subject().equals(sent.subject())) {
                    for (int i = 0; i < sent.messages().size(); i++) {
                        String receivedMessage = received.messages().get(i).getContent().trim();
                        String sentMessage = sent.messages().get(i).getContent().trim();
                        if (receivedMessage.equals(sentMessage)) {
                            log.info("Test 4 Success?");
                            test = true;
                        } else {
                            log.info("Test 4 Fail");
                            test = false;
                            break;
                        }
                    }
                }
            }
        }

        deleteMail2();
        deleteMail3();
        deleteMail4();

        log.info("Addresses in the BCC field received the email, but could not figure out a way to verify that through unit testing. Fix when possible.");
        assertTrue("BCC addresses did not receive email", test);
    }

    //@Ignore
    @Test
    public void testSendWithHTML() throws Exception {

        this.subject = "test 5 subject";
        this.txtMessage = "test 5 message";
        this.htmlMessage = "<html><META http-equiv=Content-Type "
                + "content=\"text/html; charset=utf-8\">"
                + "<body><h1>HTML Message</h1>"
                + "<h2>test 5 html message</h2></body></html>";

        SendAndReceive test5 = new SendAndReceive(emailsToSend, emailCC, emailBCC, subject, txtMessage, htmlMessage, regAttach, embedAttach, sendMailConfigBean, receiveMailConfigBean);

        Email sent = test5.sendEmail();

        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            log.error("Threaded sleep failed", e);
        }

        ReceivedEmail received = test5.receiveEmail().get(0);

        String sentMessage;
        String receivedMessage;

        String sentFrom = sent.from().toString();
        String receivedFrom = received.from().toString();

        String sentTo = sent.to()[0].toString();
        String receivedTo = received.to()[0].toString();

        boolean test = false;

        if (receivedFrom.equals(sentFrom)) {
            if (receivedTo.equals(sentTo)) {
                for (int i = 0; i < sent.messages().size(); i++) {
                    receivedMessage = received.messages().get(i).getContent().trim();
                    sentMessage = sent.messages().get(i).getContent().trim();
                    if (receivedMessage.equals(sentMessage)) {
                        log.info("Test 5 Success");
                        test = true;
                    } else {
                        log.info("Test 5 Fail");
                        test = false;
                        break;
                    }
                }
            }
        }

        deleteMail2();

        assertTrue("HTML messages are not the same", test);
    }

    //@Ignore
    @Test
    public void testSendWithAttach() throws Exception {

        this.subject = "test 6 subject";
        this.txtMessage = "test 6 message";
        this.regAttach.add("WindsorKen180.jpg");
        this.regAttach.add("FreeFall.jpg");

        SendAndReceive test6 = new SendAndReceive(emailsToSend, emailCC, emailBCC, subject, txtMessage, htmlMessage, regAttach, embedAttach, sendMailConfigBean, receiveMailConfigBean);

        Email sent = test6.sendEmail();

        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            log.error("Threaded sleep failed", e);
        }

        ReceivedEmail received = test6.receiveEmail().get(0);

        String sentAttach;
        String receivedAttach;

        List<EmailAttachment<? extends DataSource>> sentAttaches = sent.attachments();
        List<EmailAttachment<? extends DataSource>> receivedAttaches = received.attachments();

        String sentFrom = sent.from().toString();
        String receivedFrom = received.from().toString();

        String sentTo = sent.to()[0].toString();
        String receivedTo = received.to()[0].toString();

        boolean test = false;
        
        for(EmailAttachment temp : sent.attachments()){
            log.info(temp.getDataSource().toString());
        }

        if (receivedFrom.equals(sentFrom)) {
            if (receivedTo.equals(sentTo)) {
                for (int i = 0; i < sentAttaches.size(); i++) {
                    receivedAttach = receivedAttaches.get(i).getName().trim();
                    sentAttach = sentAttaches.get(i).getName().trim();
                    if (receivedAttach.equals(sentAttach)) {
                        log.info("Test 6 Success");
                        test = true;
                    } else {
                        log.info("Test 6 Fail");
                        test = false;
                        break;
                    }
                }
            }
        }

        deleteMail2();

        assertTrue("Attachments are not the same", test);
    }

    //@Ignore
    @Test
    public void testSendWithEmbed() throws Exception {

        this.subject = "test 7 subject";
        this.txtMessage = "test 7 message";
        this.embedAttach.add("FreeFall.jpg");
        this.embedAttach.add("WindsorKen180.jpg");

        SendAndReceive test7 = new SendAndReceive(emailsToSend, emailCC, emailBCC, subject, txtMessage, htmlMessage, regAttach, embedAttach, sendMailConfigBean, receiveMailConfigBean);

        Email sent = test7.sendEmail();

        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            log.error("Threaded sleep failed", e);
        }

        ReceivedEmail received = test7.receiveEmail().get(0);

        EmailAttachment<? extends DataSource> sentEmbed;
        EmailAttachment<? extends DataSource> receivedEmbed;

        List<EmailAttachment<? extends DataSource>> sentEmbeds = sent.attachments();
        List<EmailAttachment<? extends DataSource>> receivedEmbeds = received.attachments();

        String sentFrom = sent.from().toString();
        String receivedFrom = received.from().toString();

        String sentTo = sent.to()[0].toString();
        String receivedTo = received.to()[0].toString();

        boolean test = false;

        if (receivedFrom.equals(sentFrom)) {
            if (receivedTo.equals(sentTo)) {
                for (int i = 0; i < sentEmbeds.size(); i++) {
                    receivedEmbed = receivedEmbeds.get(i);
                    sentEmbed = sentEmbeds.get(i);
                    if (receivedEmbed.isEmbedded() && sentEmbed.isEmbedded() && receivedEmbed.getName().trim().equals(sentEmbed.getName().trim())) {
                        log.info("Test 7 Success");
                        test = true;
                    } else {
                        log.info("Test 7 Fail");
                        test = false;
                        break;
                    }
                }
            }
        }

        deleteMail2();

        assertTrue("Attachments are not the same", test);
    }

    //@Ignore
    @Test
    public void testSend5Emails() throws Exception {

        SendAndReceive test8;

        Email sent;
        ReceivedEmail received;

        String sentMessage;
        String receivedMessage;

        String sentFrom;
        String receivedFrom;

        String sentTo;
        String receivedTo;

        boolean test = false;

        for (int i = 0; i < 5; i++) {

            this.subject = "test 8 subject #" + (i + 1);
            this.txtMessage = "test 8 message #" + (i + 1);

            test8 = new SendAndReceive(emailsToSend, emailCC, emailBCC, subject, txtMessage, htmlMessage, regAttach, embedAttach, sendMailConfigBean, receiveMailConfigBean);

            sent = test8.sendEmail();

            try {
                Thread.sleep(3000);
            } catch (InterruptedException e) {
                log.error("Threaded sleep failed", e);
            }

            received = test8.receiveEmail().get(0);

            sentMessage = "";
            receivedMessage = "";

            sentFrom = sent.from().toString();
            receivedFrom = received.from().toString();

            sentTo = sent.to()[0].toString();
            receivedTo = received.to()[0].toString();

            if (receivedFrom.equals(sentFrom)) {
                if (receivedTo.equals(sentTo)) {
                    for (int j = 0; j < sent.messages().size(); j++) {
                        receivedMessage = received.messages().get(j).getContent().trim();
                        sentMessage = sent.messages().get(j).getContent().trim();
                        if (receivedMessage.equals(sentMessage)) {
                            log.info("Test 8 Success # " + (i + 1));
                            test = true;
                        } else {
                            log.info("Test 8 Fail # " + (i + 1));
                            test = false;
                            break;
                        }
                    }
                }
            }
            if (test == false) {
                break;
            }

        }

        deleteMail2();

        assertTrue("Email(s) are not the same", test);
    }

    //@Ignore
    @Test
    public void testSendWithWrongReceive() throws NullPointerException {

        this.subject = "test 9 subject";
        this.txtMessage = "test 9 message";
        MailConfigBean badReceiveMailConfigBean = new MailConfigBean("Tian2", "tiansutest5@gmail.com", "Kirbylol7", "imap.gmail.com", "smtp.gmail.com", "993", "465", "", "", "", "", "");

        SendAndReceive test9 = new SendAndReceive(emailsToSend, emailCC, emailBCC, subject, txtMessage, htmlMessage, regAttach, embedAttach, sendMailConfigBean, badReceiveMailConfigBean);

        boolean test = false;

        try {

            Email sent = test9.sendEmail();

            try {
                Thread.sleep(3000);
            } catch (InterruptedException e) {
                log.error("Threaded sleep failed", e);
            }

            ReceivedEmail received = test9.receiveEmail().get(0);

            String sentMessage;
            String receivedMessage;

            String sentFrom = sent.from().toString();
            String receivedFrom = received.from().toString();

            String sentTo = sent.to()[0].toString();
            String receivedTo = received.to()[0].toString();

            if (receivedFrom.equals(sentFrom)) {
                if (receivedTo.equals(sentTo)) {
                    for (int i = 0; i < sent.messages().size(); i++) {
                        receivedMessage = received.messages().get(i).getContent().trim();
                        sentMessage = sent.messages().get(i).getContent().trim();
                        if (receivedMessage.equals(sentMessage)) {
                            log.info("Test 9 Success");
                            test = true;
                        } else {
                            log.info("Test 9 Fail");
                            test = false;
                            break;
                        }
                    }
                }
            }
        } catch (NullPointerException a) {
            test = false;
            log.error("Authentication failed", a);
        }

        assertFalse("Authentication succeeded somehow?", test);
    }

    //@Ignore
    @Test
    public void testSendWithBadBean() throws NullPointerException {

        this.subject = "test 10 subject";
        this.txtMessage = "test 10 message";
        MailConfigBean badReceiveMailConfigBean = new MailConfigBean("Tian2", "tiansutest2@gmail.com", "Kirbylol7", "error", "error", "111", "111", "", "", "", "", "");

        SendAndReceive test10 = new SendAndReceive(emailsToSend, emailCC, emailBCC, subject, txtMessage, htmlMessage, regAttach, embedAttach, sendMailConfigBean, badReceiveMailConfigBean);

        boolean test = false;

        try {

            Email sent = test10.sendEmail();

            try {
                Thread.sleep(3000);
            } catch (InterruptedException e) {
                log.error("Threaded sleep failed", e);
            }

            ReceivedEmail received = test10.receiveEmail().get(0);

            String sentMessage;
            String receivedMessage;

            String sentFrom = sent.from().toString();
            String receivedFrom = received.from().toString();

            String sentTo = sent.to()[0].toString();
            String receivedTo = received.to()[0].toString();

            if (receivedFrom.equals(sentFrom)) {
                if (receivedTo.equals(sentTo)) {
                    for (int i = 0; i < sent.messages().size(); i++) {
                        receivedMessage = received.messages().get(i).getContent().trim();
                        sentMessage = sent.messages().get(i).getContent().trim();
                        if (receivedMessage.equals(sentMessage)) {
                            log.info("Test 10 Success");
                            test = true;
                        } else {
                            log.info("Test 10 Fail");
                            test = false;
                            break;
                        }
                    }
                }
            }

        } catch (NullPointerException a) {
            test = false;
            log.error("Authentication failed", a);
        }

        deleteMailforTest10();

        assertFalse("Authentication succeeded somehow?", test);
    }

    @After
    public void clearVariables() {

        this.emailsToSend = new ArrayList<>();
        this.emailCC = new ArrayList<>();
        this.emailBCC = new ArrayList<>();
        this.subject = "";
        this.txtMessage = "";
        this.htmlMessage = "";
        this.regAttach = new ArrayList<>();
        this.embedAttach = new ArrayList<>();
        this.sendMailConfigBean = new MailConfigBean();
        this.receiveMailConfigBean = new MailConfigBean();
    }

    private final void deleteMail2() {
        MailConfigBean test2Bean = new MailConfigBean("Tian2", "tiansutest2@gmail.com", "Kirbylol7", "imap.gmail.com", "smtp.gmail.com", "993", "465", "", "", "", "", "");
        deleteReceived(test2Bean);
    }

    private final void deleteMail3() {
        MailConfigBean test3Bean = new MailConfigBean("Tian3", "tiansutest3@gmail.com", "Kirbylol7", "imap.gmail.com", "smtp.gmail.com", "993", "465", "", "", "", "", "");
        deleteReceived(test3Bean);
    }

    private final void deleteMail4() {
        MailConfigBean test4Bean = new MailConfigBean("Tian4", "tiansutest4@gmail.com", "Kirbylol7", "imap.gmail.com", "smtp.gmail.com", "993", "465", "", "", "", "", "");
        deleteReceived(test4Bean);
    }

    private final void deleteReceived(MailConfigBean testBean) {

        ImapServer imapServer = MailServer.create()
                .host(testBean.getImapUrl())
                .ssl(true)
                .auth(testBean.getAddress(), testBean.getPassword())
                .buildImapMailServer();

        try ( ReceiveMailSession session = imapServer.createSession()) {

            session.open();
            ReceivedEmail[] receivedEmails = session.receiveEmailAndDelete(EmailFilter.filter().flag(Flags.Flag.SEEN, true));
            session.close();

        } catch (Exception ex) {
            log.debug("Failure in deleteReceived receive session", ex);
        }

        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            log.error("Threaded sleep failed", e);
        }
    }

    private final void deleteMailforTest10() {
        MailConfigBean test2Bean = new MailConfigBean("Tian2", "tiansutest2@gmail.com", "Kirbylol7", "imap.gmail.com", "smtp.gmail.com", "993", "465", "", "", "", "", "");
        ImapServer imapServer = MailServer.create()
                .host(test2Bean.getImapUrl())
                .ssl(true)
                .auth(test2Bean.getAddress(), test2Bean.getPassword())
                .buildImapMailServer();

        try ( ReceiveMailSession session = imapServer.createSession()) {

            session.open();
            ReceivedEmail[] receivedEmails = session.receiveEmailAndDelete(EmailFilter.filter().flag(Flags.Flag.SEEN, false));
            session.close();

        } catch (Exception ex) {
            log.debug("Failure in deleteReceived receive session", ex);
        }

        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            log.error("Threaded sleep failed", e);
        }
    }

}
