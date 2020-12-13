package com.tiansuzhong.theRoot.business;

import com.tiansuzhong.theRoot.properties.MailConfigBean;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.Arrays;
import java.util.ArrayList;
//import javax.activation.DataSource;

import javax.mail.Flags;
import jodd.mail.Email;
import jodd.mail.EmailAttachment;
import jodd.mail.EmailFilter;
//import jodd.mail.EmailMessage;
import jodd.mail.ImapServer;
import jodd.mail.MailException;
import jodd.mail.MailServer;
import jodd.mail.RFC2822AddressParser;
import jodd.mail.ReceiveMailSession;
import jodd.mail.ReceivedEmail;
import jodd.mail.SendMailSession;
import jodd.mail.SmtpServer;

/**
 * Sends and receives email(s).
 *
 * @author Tian-Su Zhong
 */
public class SendAndReceive {

    private final static Logger LOG = LoggerFactory.getLogger(SendAndReceive.class);

    private final ArrayList<String> emailsToSend;
    private final ArrayList<String> emailCC;
    private final ArrayList<String> emailBCC;
    private final String subject;
    private final String txtMessage;
    private final String htmlMessage;
    private final ArrayList<String> regAttach;
    private final ArrayList<String> embedAttach;
    private final MailConfigBean sendMailConfigBean;
    private final MailConfigBean receiveMailConfigBean;

    private final String smtpServerName;
    private final String emailSend;
    private final String emailSendPwd;

    private final String imapServerName;
    private final String emailReceived;
    private final String emailReceivedPwd;

    private final String[] emailCCArray;
    private final String[] emailBCCArray;

    /*
    
    public SendAndReceive(){
        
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
        
        this.smtpServerName = "";
        this.emailSend = "";
        this.emailSendPwd = "";
        this.emailsReceivedArray = new String[0];
        this.emailCCArray = new String[0];
        this.emailBCCArray = new String[0];
    
        this.imapServerName = this.receiveMailConfigBean.getImapUrl();
        this.emailReceived = this.receiveMailConfigBean.getAddress();
        this.emailReceivedPwd = this.receiveMailConfigBean.getPassword();
    }
     */
    
    /**
     *
     * Non-default constructor
     *
     * @param emailToSend
     * @param emailCC
     * @param txtMessage
     * @param subject
     * @param emailBCC
     * @param sendMailConfigBean
     * @param htmlMessage
     * @param regAttach
     * @param embedAttach
     * @param receiveMailConfigBean
     */
    public SendAndReceive(ArrayList<String> emailToSend, ArrayList<String> emailCC, ArrayList<String> emailBCC, String subject, String txtMessage, String htmlMessage, ArrayList<String> regAttach, ArrayList<String> embedAttach, MailConfigBean sendMailConfigBean, MailConfigBean receiveMailConfigBean) {

        this.emailsToSend = emailToSend;
        this.emailCC = emailCC;
        this.emailBCC = emailBCC;
        this.subject = subject;
        this.txtMessage = txtMessage;
        this.htmlMessage = htmlMessage;
        this.regAttach = regAttach;
        this.embedAttach = embedAttach;
        this.sendMailConfigBean = sendMailConfigBean;
        this.receiveMailConfigBean = receiveMailConfigBean;

        this.smtpServerName = this.sendMailConfigBean.getSmtpUrl();
        this.emailSend = this.sendMailConfigBean.getAddress();
        this.emailSendPwd = this.sendMailConfigBean.getPassword();

        this.imapServerName = this.receiveMailConfigBean.getImapUrl();
        this.emailReceived = this.receiveMailConfigBean.getAddress();
        this.emailReceivedPwd = this.receiveMailConfigBean.getPassword();

        this.emailCCArray = this.emailCC.toArray(new String[0]);
        this.emailBCCArray = this.emailBCC.toArray(new String[0]);

    }

    /**
     * Send method. Opens SMTP server then creates and sends an email.
     *
     * @return the generated email to be sent 
     * @throws java.lang.MailException
     */
    public final Email sendEmail() throws MailException {

        Email sendingEmail = new Email();

        if (checkEmail(emailSend) && checkEmail(emailReceived)) {

            SmtpServer smtpServer = MailServer.create()
                    .ssl(true)
                    .host(smtpServerName)
                    .auth(emailSend, emailSendPwd)
                    //.debugMode(true)
                    .buildSmtpMailServer();

            //LOG.info("SMTP Session Open");
            sendingEmail = createEmail();
            //LOG.info("Email created");

            try ( SendMailSession session = smtpServer.createSession()) {

                session.open();
                session.sendMail(sendingEmail);
                //LOG.info("Email sent");
            }

        } else {
            LOG.info("Unable to send sendingEmail because either send or receive addresses are invalid");
        }

        return sendingEmail;
    }

    /**
     * Receive method. Opens IMAP server to receive any incoming emails from
     * sender.
     *
     * @return a list of received emails
     */
    public final ArrayList<ReceivedEmail> receiveEmail() {

        ArrayList<ReceivedEmail> allReceivedEmails = null;

        ImapServer imapServer = MailServer.create()
                .host(imapServerName)
                .ssl(true)
                .auth(emailReceived, emailReceivedPwd)
                .buildImapMailServer();

        try ( ReceiveMailSession session = imapServer.createSession()) {

            session.open();
            ReceivedEmail[] receivedEmails = session.receiveEmailAndMarkSeen(EmailFilter.filter().flag(Flags.Flag.SEEN, false));

            if (receivedEmails != null) {
                allReceivedEmails = new ArrayList<>();
                allReceivedEmails.addAll(Arrays.asList(receivedEmails));
            }

            session.close();

        }catch(MailException e){
            LOG.error("Unable to send sendingEmail because either send or receive addresses are invalid");
        }
        
        return allReceivedEmails;
    }

    /**
     * Creates an email. Can add to the To, CC and BCC fields, subject, text and
     * HTML messages and attachments.
     *
     * @return the generated email
     */
    private Email createEmail() {

        Email createdEmail = Email.create()
                .from(emailSend)
                .to(emailReceived);
        //LOG.info("Basic email created");

        if (!(emailsToSend.isEmpty()) && checkEmails(emailsToSend)) {
            ArrayList<String> temp = new ArrayList<>();
            temp.add(emailReceived);
            temp.addAll(1, emailsToSend);
            temp.trimToSize();
            String[] emailsReceivedArray = temp.toArray(new String[temp.size()]);
            createdEmail.to(emailsReceivedArray);
            //LOG.info("emailsToSend added");
        }
        //LOG.info("1");

        if (!(emailCC.isEmpty()) && checkEmails(emailCC)) {
            createdEmail.cc(emailCCArray);
            //LOG.info("emailCC added");
        }
        //LOG.info("2");

        if (!(emailBCC.isEmpty()) && checkEmails(emailBCC)) {
            createdEmail.bcc(emailBCCArray);
            //LOG.info("emailBCC added");
        }
        //LOG.info("3");

        if (!(subject.isEmpty())) {
            createdEmail.subject(subject);
            //LOG.info("subject added");
        }
        //LOG.info("4");

        if (!(txtMessage.isEmpty())) {
            createdEmail.textMessage(txtMessage);
            //LOG.info("txtMessage added");
        }
        //LOG.info("5");

        if (!(htmlMessage.isEmpty())) {
            createdEmail.htmlMessage(htmlMessage);
            //LOG.info("htmlMessage added");
        }
        //LOG.info("6");

        if (!(embedAttach.isEmpty())) {

            this.embedAttach.forEach(entry -> {
                createdEmail.embeddedAttachment(EmailAttachment.with().content(new File(entry)));
            });
            //LOG.info("embedAttach added");

        }
        //LOG.info("7");

        if (!(regAttach.isEmpty())) {

            this.regAttach.forEach(entry -> {
                createdEmail.attachment(EmailAttachment.with().content(entry));
            });
            //LOG.info("regAttach added");

        }
        //LOG.info("8");

        return createdEmail;
    }

    /**
     * Verifies the condition of a single email.
     *
     * @return a Boolean representing whether or not a single email is valid
     */
    private boolean checkEmail(String address) {
        return RFC2822AddressParser.STRICT.parseToEmailAddress(address) != null;
    }

    /**
     * Verifies the condition of a multiple emails.
     *
     * @return a Boolean representing whether or not all emails are valid
     */
    private boolean checkEmails(ArrayList<String> addresses) {

        boolean valid = true;

        for (String address : addresses) {
            if (valid == false || RFC2822AddressParser.STRICT.parseToEmailAddress(address) == null) {
                valid = false;
            }
        }
        return valid;
    }
}
