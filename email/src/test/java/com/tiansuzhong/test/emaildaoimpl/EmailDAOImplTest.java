/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.tiansuzhong.test.emaildaoimpl;

import com.tiansuzhong.theRoot.persistence.EmailDAO;
import com.tiansuzhong.theRoot.persistence.EmailDAOImpl;
import com.tiansuzhong.theRoot.properties.EmailBean;
import com.tiansuzhong.theRoot.properties.EmailTableFXBean;
import com.tiansuzhong.theRoot.properties.FolderTreeFXBean;
import com.tiansuzhong.theRoot.properties.MailConfigFXBean;
import com.tiansuzhong.theRoot.properties.propertiesmanager.PropertiesManager;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.io.StringReader;
import java.sql.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Scanner;
import javafx.collections.ObservableList;
import jodd.mail.Email;
import jodd.mail.EmailAttachment;
import org.junit.AfterClass;
import static org.junit.Assert.assertEquals;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 
 * Persistence tests
 *
 * @author Tian-Su Zhong
 */
public class EmailDAOImplTest {
    private final static Logger LOG = LoggerFactory.getLogger(EmailDAOImplTest.class);

    private static String URL;
    private static String USER;
    private static String PASSWORD;
    
    private EmailDAO DAO;
    
    public EmailDAOImplTest() throws IOException {
        
        MailConfigFXBean properties = new MailConfigFXBean();
        PropertiesManager pm = new PropertiesManager();
        pm.loadTextProperties(properties, "", "emailConfig");
        
        URL = properties.getMysqlURL();
        USER = properties.getMysqlUser();
        PASSWORD = properties.getMysqlPassword();
        
        DAO = new EmailDAOImpl();
    }
    
    @Before
    public void seedDatabase() {
        LOG.info("@Before seeding");

        final String seedDataScript = loadAsString("createEmailTablesTest.sql");
        try ( Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);) {
            for (String statement : splitStatements(new StringReader(seedDataScript), ";")) {
                connection.prepareStatement(statement).execute();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed seeding database", e);
        }
    }
    
    //@Ignore
    @Test
    public void testFind() throws SQLException {
        
        ArrayList<EmailBean> temp = DAO.find("subject2");
        String result = temp.get(0).email.subject();
        
        LOG.info("testFind row result = "+result);
        
        assertEquals("testFind: ", "subject2", result);
    }
    
    //@Ignore
    @Test
    public void testFindByFolder() throws SQLException {
        
        ObservableList<EmailTableFXBean> temp = DAO.findByFolder("Inbox");
        int result = temp.size();
        
        LOG.info("testFindByFolder row result = "+result);
        
        assertEquals("testFindByFolder: ", 7, result);
    }
    
    //@Ignore
    @Test
    public void testFindAllEmails() throws SQLException {
        
        ObservableList<EmailTableFXBean> temp = DAO.findAllEmails();
        String result = temp.get(0).getSubject();
        
        LOG.info("testFindAllEmails row result = "+result);
        
        assertEquals("testFindAllEmails: ", "subject1", result);
    }
    
    //@Ignore
    @Test
    public void testFindAllFolders() throws SQLException {
        
        ObservableList<FolderTreeFXBean> temp = DAO.findAllFolders();
        String result = temp.get(0).getFolderName();
        
        LOG.info("testFindAllFolders row result = "+result);
        
        assertEquals("testFindAllFolders: ", "Inbox", result);
    }
    
    //@Ignore
    @Test
    public void testCreate() throws SQLException, ParseException {
        
        ArrayList<String> emailsToSend = new ArrayList<>();
        ArrayList<String> emailCC = new ArrayList<>();
        ArrayList<String> emailBCC = new ArrayList<>();
        ArrayList<String> regAttach = new ArrayList<>();
        ArrayList<String> embedAttach = new ArrayList<>();
        ArrayList<String> folders = new ArrayList<>();
        
        emailsToSend.add("tiansutest2@gmail.com");
        emailCC.add("tiansutest3@gmail.com");
        emailBCC.add("tiansutest4@gmail.com");
        regAttach.add("FreeFall.jpg");
        embedAttach.add("WindsorKen180.jpg");
        
        folders.add("Drafts");
        
        Email tempEmail = instantiateTempEmail("tiansutest1@gmail.com", "subject2", "2020-11-12", "textMessage1", "", emailsToSend, emailCC, emailBCC, regAttach, embedAttach);
        
        EmailBean tempBean = new EmailBean(-1, folders, LocalDateTime.now(), tempEmail);
        int result = DAO.create(tempBean);
        
        LOG.info("testCreate row result = "+result);
        
        assertEquals("testCreate: ", 7, result);
    }
    
    //@Ignore
    @Test
    public void testDelete() throws SQLException {
        
        int result = DAO.delete(1);
        
        LOG.info("testDelete row result = "+result);
        
        assertEquals("testDelete: ", 1, result);
    }
    
    //@Ignore
    @Test
    public void testUpdate() throws SQLException, ParseException {
        
        ArrayList<String> emailsToSend = new ArrayList<>();
        ArrayList<String> emailCC = new ArrayList<>();
        ArrayList<String> emailBCC = new ArrayList<>();
        ArrayList<String> regAttach = new ArrayList<>();
        ArrayList<String> embedAttach = new ArrayList<>();
        ArrayList<String> folders = new ArrayList<>();
        
        emailsToSend.add("tiansutest2@gmail.com");
        emailCC.add("tiansutest3@gmail.com");
        emailBCC.add("tiansutest4@gmail.com");
        regAttach.add("FreeFall.jpg");
        embedAttach.add("WindsorKen180.jpg");
        
        folders.add("Drafts");
        
        Email tempEmail = instantiateTempEmail("tiansutest1@gmail.com", "subject2", "2020-11-12", "textMessage1", "", emailsToSend, emailCC, emailBCC, regAttach, embedAttach);
        
        EmailBean tempBean = new EmailBean(1, folders, LocalDateTime.now(), tempEmail);
        int result = DAO.update(tempBean);
        
        LOG.info("testUpdate row result = "+result);
        
        assertEquals("testCreate: ", 9, result);
    }
    
    @AfterClass
    public static void seedAfterTestCompleted() throws IOException {
        LOG.info("@AfterClass seeding");
        new EmailDAOImplTest().seedDatabase();
    }
    
    private String loadAsString(final String path) {
        try ( InputStream inputStream = Thread.currentThread().getContextClassLoader().getResourceAsStream(path);  Scanner scanner = new Scanner(inputStream)) {
            return scanner.useDelimiter("\\A").next();
        } catch (IOException e) {
            throw new RuntimeException("Unable to close input stream.", e);
        }
    }

    private List<String> splitStatements(Reader reader, String statementDelimiter) {
        final BufferedReader bufferedReader = new BufferedReader(reader);
        final StringBuilder sqlStatement = new StringBuilder();
        final List<String> statements = new LinkedList<>();
        try {
            String line;
            while ((line = bufferedReader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || isComment(line)) {
                    continue;
                }
                sqlStatement.append(line);
                if (line.endsWith(statementDelimiter)) {
                    statements.add(sqlStatement.toString());
                    sqlStatement.setLength(0);
                }
            }
            return statements;
        } catch (IOException e) {
            throw new RuntimeException("Failed parsing sql", e);
        }
    }

    private boolean isComment(final String line) {
        return line.startsWith("--") || line.startsWith("//") || line.startsWith("/*");
    }
    
    private Email instantiateTempEmail(String from, String subject, String date, String textMessage, String htmlMessage, ArrayList<String> emailsToSend, ArrayList<String> emailCC, ArrayList<String> emailBCC, ArrayList<String> regAttach, ArrayList<String> embedAttach) throws ParseException{
        Email temp = new Email();
        
        temp.from(from);
        temp.subject(subject);
        temp.sentDate((new SimpleDateFormat("yyyy-MM-dd")).parse(date));
        temp.textMessage(textMessage);
        temp.htmlMessage(htmlMessage);
        for (String tempTo : emailsToSend){
            temp.to(tempTo);
        }
        for (String tempCC : emailCC){
            temp.cc(tempCC);
        }
        for (String tempBCC : emailBCC){
            temp.bcc(tempBCC);
        }
        for (String tempAttach : regAttach){
            temp.attachment(EmailAttachment.with().content(tempAttach));
        }
        for (String tempEmbed : embedAttach){
            temp.embeddedAttachment(EmailAttachment.with().content(new File(tempEmbed)));
        }
        
        return temp;
    }
    
}
