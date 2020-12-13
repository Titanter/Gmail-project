package com.tiansuzhong.theRoot.persistence;

import com.tiansuzhong.theRoot.properties.EmailBean;
import com.tiansuzhong.theRoot.properties.EmailTableFXBean;
import com.tiansuzhong.theRoot.properties.FolderTreeFXBean;
import com.tiansuzhong.theRoot.properties.MailConfigFXBean;
import com.tiansuzhong.theRoot.properties.propertiesmanager.PropertiesManager;
import java.io.File;
import java.io.IOException;
import java.io.StringReader;

import java.sql.*;
import java.util.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import jodd.mail.EmailAddress;
import jodd.mail.EmailAttachment;
import jodd.mail.EmailMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Persistence methods to manipulate database information
 *
 * @author Tian-Su Zhong
 */
public class EmailDAOImpl implements EmailDAO {

    private final static Logger LOG = LoggerFactory.getLogger(EmailDAOImpl.class);
    
    // This information should be coming from a Properties file
    private static String URL;
    private static String USER;
    private static String PASSWORD;

    public EmailDAOImpl() throws IOException {
        
        MailConfigFXBean properties = new MailConfigFXBean();
        PropertiesManager pm = new PropertiesManager();
        pm.loadTextProperties(properties, "", "emailConfig");
        
        URL = properties.getMysqlURL();
        USER = properties.getMysqlUser();
        PASSWORD = properties.getMysqlPassword();
    }

    /**
     * Retrieve one record from the given table based on the primary key
     *
     * @param id
     * @return The MailConfigBean object
     * @throws java.sql.SQLException
     */
    @Override
    public ArrayList<EmailBean> find(String toFind) throws SQLException {

        //LOG.info("find() start");

        ArrayList<EmailBean> results = new ArrayList<>();

        String selectQuery = "SELECT E.id, E.fromEmail, E.subject, E.sendDate, E.textMessage, E.htmlMessage "
                + "FROM email E "
                + "JOIN emailToAddress ON E.id = emailId "
                + "JOIN addresses AD ON recipientId = AD.id "
                + "WHERE E.subject = ? OR AD.address = ?";

        try ( Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);  PreparedStatement pStatement = connection.prepareStatement(selectQuery);) {

            pStatement.setString(1, toFind);
            pStatement.setString(2, toFind);

            try ( ResultSet resultSet = pStatement.executeQuery()) {
                while (resultSet.next()) {
                    results.add(createEmailData(resultSet));
                }
            }
        }

        //LOG.info("find() end. Results: " + results.size());
        return results;
    }

    /**
     * Private method that creates an object of type EmailBean from the current
     * record in the ResultSet
     *
     * @param resultSet
     * @return an EmailBean
     * @throws SQLException
     */
    private EmailBean createEmailData(ResultSet resultSet) throws SQLException {

        //LOG.info("createEmailData() start");

        EmailBean emailBean = new EmailBean();

        emailBean.setId(resultSet.getInt("E.id"));
        emailBean.setReceivedDate((resultSet.getTimestamp("E.sendDate")).toLocalDateTime());
        emailBean.email.from(resultSet.getString("E.fromEmail"));
        emailBean.email.subject(resultSet.getString("E.subject"));
        emailBean.email.sentDate((resultSet.getTimestamp("E.sendDate")));
        emailBean.email.textMessage((resultSet.getClob("E.textMessage")).toString());
        emailBean.email.htmlMessage((resultSet.getClob("E.htmlMessage")).toString());

        emailBean = setEmailFolders(emailBean);
        emailBean = setEmailRecipients(emailBean);
        emailBean = setEmailAttach(emailBean);

        //LOG.info("createEmailData() end");

        return emailBean;
    }

    private EmailBean setEmailFolders(EmailBean emailBean) throws SQLException {

        //LOG.info("setEmailFolders() start");

        int emailId = emailBean.getId();
        ArrayList<String> folders = new ArrayList<>();

        String selectQuery = "SELECT F.folder "
                + "FROM folders F "
                + "JOIN emailToFolders ON F.id = folderId "
                + "JOIN email E ON emailId = E.id "
                + "WHERE E.id = ?";

        try ( Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);  PreparedStatement pStatement = connection.prepareStatement(selectQuery);) {

            pStatement.setInt(1, emailId);

            try ( ResultSet resultSet = pStatement.executeQuery()) {
                while (resultSet.next()) {
                    folders.add(resultSet.getString("F.folder"));
                }
            }
        }

        emailBean.setFolders(folders);

        //LOG.info("setEmailFolders() end");

        return emailBean;
    }

    private EmailBean setEmailRecipients(EmailBean emailBean) throws SQLException {

        //LOG.info("setEmailRecipients() start");

        int emailId = emailBean.getId();
        ArrayList<String> to = new ArrayList<>();
        ArrayList<String> cc = new ArrayList<>();
        ArrayList<String> bcc = new ArrayList<>();
        String address = "";

        String selectQuery = "SELECT A.address, ETAD.isTo, ETAD.isCC, ETAD.isBCC "
                + "FROM addresses A "
                + "JOIN emailToAddress ETAD ON A.id = recipientId "
                + "JOIN email E ON emailId = E.id "
                + "WHERE E.id = ?";

        try ( Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);  PreparedStatement pStatement = connection.prepareStatement(selectQuery);) {

            pStatement.setInt(1, emailId);

            try ( ResultSet resultSet = pStatement.executeQuery()) {
                while (resultSet.next()) {
                    address = resultSet.getString("A.address");

                    if (resultSet.getBoolean("ETAD.isTo")) {
                        to.add(address);
                    } else if (resultSet.getBoolean("ETAD.isCC")) {
                        cc.add(address);
                    } else if (resultSet.getBoolean("ETAD.isBCC")) {
                        bcc.add(address);
                    }
                }
            }
        }

        String[] toArray = to.toArray(new String[0]);
        String[] ccArray = cc.toArray(new String[0]);
        String[] bccArray = bcc.toArray(new String[0]);

        emailBean.email.to(toArray);
        emailBean.email.cc(ccArray);
        emailBean.email.bcc(bccArray);

        //LOG.info("setEmailRecipients() end");

        return emailBean;
    }

    private EmailBean setEmailAttach(EmailBean emailBean) throws SQLException {

        //LOG.info("setEmailAttach() start");

        int emailId = emailBean.getId();

        String selectQuery = "SELECT A.CID, A.fileName, A.attachFile "
                + "FROM attachments A "
                + "JOIN emailToAttachments ON A.id = attachId "
                + "JOIN email E ON emailId = E.id "
                + "WHERE E.id = ?";

        try ( Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);  PreparedStatement pStatement = connection.prepareStatement(selectQuery);) {

            pStatement.setInt(1, emailId);

            try ( ResultSet resultSet = pStatement.executeQuery()) {
                while (resultSet.next()) {
                    String name = resultSet.getString("A.fileName");
                    String cid = resultSet.getString("A.CID");
                    byte[] blob = resultSet.getBytes("A.attachFile");
                    
                    if (cid.equals(name)) {
                        emailBean.email.embeddedAttachment(EmailAttachment.with().content(new File(name)));
                        /*
                        emailBean.email.embeddedAttachment(EmailAttachment.with().contentId(cid));
                        emailBean.email.embeddedAttachment(EmailAttachment.with().name(name));
                        if(blob != null){
                            emailBean.email.embeddedAttachment(EmailAttachment.with().content(blob));
                        }
                        */
                    } else {
                        emailBean.email.attachment(EmailAttachment.with().content(name));
                        /*
                        emailBean.email.attachment(EmailAttachment.with().contentId(cid));
                        emailBean.email.attachment(EmailAttachment.with().name(name));
                        if(blob != null){
                            emailBean.email.attachment(EmailAttachment.with().content(blob));
                        }
                        */
                    }
                }
            }
        }

        //LOG.info("setEmailAttach() end");

        return emailBean;
    }
    
    /**
     * Retrieve one record from the given table based on the primary key
     *
     * @param id
     * @return The MailConfigBean object
     * @throws java.sql.SQLException
     */
    @Override
    public ObservableList<EmailTableFXBean> findByFolder(String toFind) throws SQLException {

        //LOG.info("find() start");

         ObservableList<EmailTableFXBean> results = FXCollections.observableArrayList();

        String selectQuery = "SELECT E.id, E.fromEmail, E.subject, E.sendDate, E.textMessage, E.htmlMessage "
                + "FROM email E "
                + "JOIN emailToFolders ON E.id = emailId "
                + "JOIN folders F ON folderId = F.id "
                + "WHERE F.Folder = ?";

        try ( Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);  PreparedStatement pStatement = connection.prepareStatement(selectQuery);) {

            pStatement.setString(1, toFind);

            try ( ResultSet resultSet = pStatement.executeQuery()) {
                while (resultSet.next()) {
                    EmailTableFXBean temp = new EmailTableFXBean();
                    temp.setId(resultSet.getInt("id"));
                    temp.setFrom(resultSet.getString("fromEmail"));
                    temp.setSubject(resultSet.getString("subject"));
                    temp.setSendDate((resultSet.getTimestamp("sendDate")).toString());
                    results.add(temp);
                }
            }
        }
        
        for(EmailTableFXBean bean : results){
            bean.setEmailList(results);
        }

        //LOG.info("find() end. Results: " + results.size());
        return results;
    }
    
    @Override
    public ObservableList<EmailTableFXBean> findAllEmails() throws SQLException{
        ObservableList<EmailTableFXBean> results = FXCollections.observableArrayList();

        String selectQuery = "SELECT id, fromEmail, subject, sendDate FROM email";

        try ( Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);  PreparedStatement pStatement = connection.prepareStatement(selectQuery);) {
            try ( ResultSet resultSet = pStatement.executeQuery()) {
                while (resultSet.next()) {
                    EmailTableFXBean temp = new EmailTableFXBean();
                    temp.setId(resultSet.getInt("id"));
                    temp.setFrom(resultSet.getString("fromEmail"));
                    temp.setSubject(resultSet.getString("subject"));
                    temp.setSendDate((resultSet.getTimestamp("sendDate")).toString());
                    results.add(temp);
                }
            }
        }
        
        for(EmailTableFXBean bean : results){
            bean.setEmailList(results);
        }
        
        return results;
    }
    
    @Override
    public ObservableList<FolderTreeFXBean> findAllFolders() throws SQLException{
        ObservableList<FolderTreeFXBean> results = FXCollections.observableArrayList();

        String selectQuery = "SELECT * FROM folders";

        try ( Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);  PreparedStatement pStatement = connection.prepareStatement(selectQuery);) {
            try ( ResultSet resultSet = pStatement.executeQuery()) {
                while (resultSet.next()) {
                    FolderTreeFXBean temp = new FolderTreeFXBean();
                    temp.setId(resultSet.getInt("id"));
                    temp.setFolderName(resultSet.getString("folder"));
                    results.add(temp);
                }
            }
        }
        
        for(FolderTreeFXBean bean : results){
            bean.setFolderList(results);
        }
        
        return results;
    }

    /**
     * This method adds a emailBean object as a record to the database. The
     * column list does not include ID as this is an auto increment value in the
     * table.
     *
     * @param emailBean
     * @return The number of records created, should always be 1
     * @throws SQLException
     */
    @Override
    public int create(EmailBean emailBean) throws SQLException {

        //LOG.info("create() start");

        int result;

        int recordNum = -1;

        String createQuery = "INSERT INTO email (fromEmail, subject, sendDate, textMessage, htmlMessage) VALUES (?,?,?,?,?)";

        try ( Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);  PreparedStatement ps = connection.prepareStatement(createQuery, Statement.RETURN_GENERATED_KEYS);) {

            ps.setString(1, emailBean.email.from().toString());
            ps.setNull(2, Types.VARCHAR);
            ps.setNull(3, Types.DATE);
            ps.setNull(4, Types.CLOB);
            ps.setNull(5, Types.CLOB);

            if (!(emailBean.email.subject().isEmpty())) {
                ps.setString(2, emailBean.email.subject());
            }

            if (!(emailBean.email.sentDate() == null)) {
                ps.setTimestamp(3, new Timestamp(emailBean.email.sentDate().getTime()));
            }

            for (EmailMessage message : emailBean.email.messages()) {
                String type = message.getMimeType();

                if (type.equals("text/plain")) {
                    ps.setClob(4, new StringReader(message.getContent()));
                } else if (type.equals("text/html")) {
                    ps.setClob(5, new StringReader(message.getContent()));
                }
            }

            result = ps.executeUpdate();

            try ( ResultSet rs = ps.getGeneratedKeys();) {
                if (rs.next()) {
                    recordNum = rs.getInt(1);
                }
                emailBean.setId(recordNum);
            }
        }

        result += insertAddresses(emailBean, recordNum);
        result += insertAttach(emailBean, recordNum);
        result += insertNewETF(emailBean, recordNum);

        //LOG.info("create() end");

        return result;
    }

    private int insertAddresses(EmailBean emailBean, int recordNum) throws SQLException {

        //LOG.info("insertAddresses() start");

        int result = 0;

        EmailAddress[] to = emailBean.email.to();
        EmailAddress[] cc = emailBean.email.cc();
        EmailAddress[] bcc = emailBean.email.bcc();

        for (EmailAddress tempAddress : to) {
            String trueAddress = tempAddress.getEmail();
            int addressId = findAddressId(trueAddress);
            if (addressId == -1) {
                result += insertNewAddress(trueAddress);
                addressId = findAddressId(trueAddress);
            }
            result += insertNewETAD(recordNum, addressId, true, false, false);
        }

        for (EmailAddress tempAddress : cc) {
            String trueAddress = tempAddress.getEmail();
            int addressId = findAddressId(trueAddress);
            if (addressId == -1) {
                result += insertNewAddress(trueAddress);
                addressId = findAddressId(trueAddress);
            }
            result += insertNewETAD(recordNum, addressId, false, true, false);
        }

        for (EmailAddress tempAddress : bcc) {
            String trueAddress = tempAddress.getEmail();
            int addressId = findAddressId(trueAddress);
            if (addressId == -1) {
                result += insertNewAddress(trueAddress);
                addressId = findAddressId(trueAddress);
            }
            result += insertNewETAD(recordNum, addressId, false, false, true);
        }

        //LOG.info("insertAddresses() end");

        return result;
    }

    private int findAddressId(String toFind) throws SQLException {

        //LOG.info("findAddressId() start");

        int result = -1;

        String selectQuery = "SELECT id FROM addresses WHERE address = ?";

        try ( Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);  PreparedStatement pStatement = connection.prepareStatement(selectQuery);) {

            pStatement.setString(1, toFind);

            try ( ResultSet resultSet = pStatement.executeQuery()) {
                while (resultSet.next()) {
                    result = resultSet.getInt("id");
                }
            }
        }

        //LOG.info("findAddressId() end");

        return result;
    }

    private int insertNewAddress(String address) throws SQLException {

        //LOG.info("insertNewAddress() start");

        int result;

        String createQuery = "INSERT INTO addresses (address) VALUES (?)";

        try ( Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);  PreparedStatement ps = connection.prepareStatement(createQuery, Statement.RETURN_GENERATED_KEYS);) {

            ps.setString(1, address);

            result = ps.executeUpdate();
        }

        //LOG.info("insertNewAddress() end");

        return result;
    }

    private int insertNewETAD(int recordNum, int addressId, boolean isTo, boolean isCC, boolean isBCC) throws SQLException {

        //LOG.info("insertNewETAD() start");

        int result;

        String createQuery = "INSERT INTO emailToAddress (emailId, recipientId, isTo, isCC, isBCC) VALUES (?,?,?,?,?)";

        try ( Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);  PreparedStatement ps = connection.prepareStatement(createQuery, Statement.RETURN_GENERATED_KEYS);) {

            ps.setInt(1, recordNum);
            ps.setInt(2, addressId);
            ps.setBoolean(3, isTo);
            ps.setBoolean(4, isCC);
            ps.setBoolean(5, isBCC);

            result = ps.executeUpdate();
        }

        //LOG.info("insertNewETAD() end");

        return result;
    }

    private int insertAttach(EmailBean emailBean, int recordNum) throws SQLException {

        //LOG.info("insertAttach() start");

        int result = 0;

        for (EmailAttachment attachment : emailBean.email.attachments()) {
            int attachId = findAttachId(attachment);
            if (attachId == -1) {
                result += insertNewAttach(attachment);
                attachId = findAttachId(attachment);
            }
            result += insertNewETAT(recordNum, attachId);
        }

        //LOG.info("insertAttach() end");

        return result;
    }

    private int findAttachId(EmailAttachment attachment) throws SQLException {

        //LOG.info("findAttachId() start");

        int result = -1;

        String filename = attachment.getName();

        String selectQuery = "SELECT id FROM attachments WHERE fileName = ?";

        try ( Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);  PreparedStatement pStatement = connection.prepareStatement(selectQuery);) {

            pStatement.setString(1, filename);

            try ( ResultSet resultSet = pStatement.executeQuery()) {
                while (resultSet.next()) {
                    result = resultSet.getInt("id");
                }
            }
        }

        //LOG.info("findAttachId() end");

        return result;
    }

    private int insertNewAttach(EmailAttachment attachment) throws SQLException {

        //LOG.info("insertNewAttach() start");

        int result;

        String filename = attachment.getName();
        String cid;

        if (attachment.isEmbedded()) {
            cid = filename;
        } else {
            cid = "";
        }

        String createQuery = "INSERT INTO attachments (CID, fileName, attachFile) VALUES (?,?,?)";

        try ( Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);  PreparedStatement ps = connection.prepareStatement(createQuery, Statement.RETURN_GENERATED_KEYS);) {

            ps.setString(1, cid);
            ps.setString(2, filename);
            ps.setBytes(3, attachment.toByteArray());

            result = ps.executeUpdate();
        }

        //LOG.info("insertNewAttach() end");

        return result;
    }

    private int insertNewETAT(int recordNum, int attachId) throws SQLException {

        //LOG.info("insertNewETAT() start");

        int result;

        String createQuery = "INSERT INTO emailToAttachments (emailId, attachId) VALUES (?,?)";

        try ( Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);  PreparedStatement ps = connection.prepareStatement(createQuery, Statement.RETURN_GENERATED_KEYS);) {

            ps.setInt(1, recordNum);
            ps.setInt(2, attachId);

            result = ps.executeUpdate();
        }

        //LOG.info("insertNewETAT() end");

        return result;
    }

    private int insertNewETF(EmailBean emailBean, int recordNum) throws SQLException {

        //LOG.info("insertNewETF() start");

        int result = 0;

        String createQuery = "INSERT INTO emailToFolders (emailId, folderId) VALUES (?,?)";

        for (String folder : emailBean.getFolders()) {
            int folderId = findFolderId(folder);

            try ( Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);  PreparedStatement ps = connection.prepareStatement(createQuery, Statement.RETURN_GENERATED_KEYS);) {

                ps.setInt(1, recordNum);
                ps.setInt(2, folderId);

                result = ps.executeUpdate();
            }
        }

        //LOG.info("insertNewETF() end");

        return result;
    }

    private int findFolderId(String folder) throws SQLException {

        //LOG.info("findFolderId() start");

        int result = -1;

        String selectQuery = "SELECT id FROM folders WHERE folder = ?";

        try ( Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);  PreparedStatement pStatement = connection.prepareStatement(selectQuery);) {

            pStatement.setString(1, folder);

            try ( ResultSet resultSet = pStatement.executeQuery()) {
                while (resultSet.next()) {
                    result = resultSet.getInt("id");
                }
            }
        }

        //LOG.info("findFolderId() end");

        return result;
    }

    /**
     * This method deletes a single record based on the criteria of the primary
     * key field ID value. It should return either 0 meaning that there is no
     * record with that ID or 1 meaning a single record was deleted. If the
     * value is greater than 1 then something unexpected has happened. A
     * criteria other than ID may delete more than one record.
     *
     * @param id The primary key to use to identify the record that must be
     * deleted
     * @return The number of records deleted, should be 0 or 1
     * @throws SQLException
     */
    @Override
    public int delete(int id) throws SQLException {

        //LOG.info("delete() start");

        int result = 0;

        //String deleteFK = "SET FOREIGN_KEY_CHECKS = 0";
        //String createFK = "SET FOREIGN_KEY_CHECKS = 1";
        
        String deleteEmailQuery = "DELETE FROM email WHERE id = ?";
        String deleteETADQuery = "DELETE FROM emailToAddress WHERE emailId = ?";
        String deleteETATQuery = "DELETE FROM emailToAttachments WHERE emailId = ?";
        String deleteETFQuery = "DELETE FROM emailToFolders WHERE emailId = ?";
        
        /*
        try ( Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);  PreparedStatement ps = connection.prepareStatement(deleteFK);) {
            ps.execute();
        }
        */

        try ( Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);  PreparedStatement ps = connection.prepareStatement(deleteEmailQuery);) {
            ps.setInt(1, id);
            result += ps.executeUpdate();
        }
        
        
        try ( Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);  PreparedStatement ps = connection.prepareStatement(deleteETADQuery);) {
            ps.setInt(1, id);
            result += ps.executeUpdate();
        }

        try ( Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);  PreparedStatement ps = connection.prepareStatement(deleteETATQuery);) {
            ps.setInt(1, id);
            result += ps.executeUpdate();
        }

        try ( Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);  PreparedStatement ps = connection.prepareStatement(deleteETFQuery);) {
            ps.setInt(1, id);
            result += ps.executeUpdate();
        }
        
        /*
        try ( Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);  PreparedStatement ps = connection.prepareStatement(createFK);) {
            ps.execute();
        }
        */

        //LOG.info("delete() end");

        return result;
    }

    /**
     * This method will update all the fields of a record except ID. Usually
     * updates are tied to specific fields and so only those fields need appear
     * in the SQL statement.
     *
     * @param emailBean An object with an existing ID and new data in the fields
     * @return The number of records updated, should be 0 or 1
     * @throws SQLException
     *
     */
    @Override
    public int update(EmailBean emailBean) throws SQLException {

        //LOG.info("update() start");

        int result;

        int recordNum = emailBean.getId();

        String updateEmailQuery = "UPDATE email SET fromEmail=?, subject=?, sendDate=?, textMessage=?, htmlMessage=? WHERE id = ?";

        try ( Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);  PreparedStatement ps = connection.prepareStatement(updateEmailQuery);) {

            ps.setString(1, emailBean.email.from().toString());
            ps.setNull(2, Types.VARCHAR);
            ps.setNull(3, Types.DATE);
            ps.setNull(4, Types.CLOB);
            ps.setNull(5, Types.CLOB);
            ps.setInt(6, emailBean.getId());

            if (!(emailBean.email.subject().isEmpty())) {
                ps.setString(2, emailBean.email.subject());
            }

            if (!(emailBean.email.sentDate() == null)) {
                ps.setTimestamp(3, new Timestamp(emailBean.email.sentDate().getTime()));
            }

            for (EmailMessage message : emailBean.email.messages()) {
                String type = message.getMimeType();

                if (type.equals("text/plain")) {
                    ps.setClob(4, new StringReader(message.getContent()));
                } else if (type.equals("text/html")) {
                    ps.setClob(5, new StringReader(message.getContent()));
                }
            }

            result = ps.executeUpdate();
        }

        result += updateAddresses(emailBean, recordNum);
        result += updateAttach(emailBean, recordNum);
        result += updateETF(emailBean, recordNum);

        //LOG.info("update() end");

        return result;
    }

    private int updateAddresses(EmailBean emailBean, int recordNum) throws SQLException {

        //LOG.info("updateAddresses() start");

        int result = 0;
        
        String deleteETADQuery = "DELETE FROM emailToAddress WHERE emailId = ?";
        
        EmailAddress[] to = emailBean.email.to();
        EmailAddress[] cc = emailBean.email.cc();
        EmailAddress[] bcc = emailBean.email.bcc();
        
        try ( Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);  PreparedStatement ps = connection.prepareStatement(deleteETADQuery);) {
            ps.setInt(1, recordNum);
            result += ps.executeUpdate();
        }

        for (EmailAddress tempAddress : to) {
            String trueAddress = tempAddress.getEmail();
            int addressId = findAddressId(trueAddress);
            if (addressId == -1) {
                result += insertNewAddress(trueAddress);
                addressId = findAddressId(trueAddress);
            }
            result += updateNewETAD(recordNum, addressId, true, false, false);
        }

        for (EmailAddress tempAddress : cc) {
            String trueAddress = tempAddress.getEmail();
            int addressId = findAddressId(trueAddress);
            if (addressId == -1) {
                result += insertNewAddress(trueAddress);
                addressId = findAddressId(trueAddress);
            }
            result += updateNewETAD(recordNum, addressId, false, true, false);
        }

        for (EmailAddress tempAddress : bcc) {
            String trueAddress = tempAddress.getEmail();
            int addressId = findAddressId(trueAddress);
            if (addressId == -1) {
                result += insertNewAddress(trueAddress);
                addressId = findAddressId(trueAddress);
            }
            result += updateNewETAD(recordNum, addressId, false, false, true);
        }

        //LOG.info("updateAddresses() end");

        return result;
    }

    private int updateNewETAD(int recordNum, int addressId, boolean isTo, boolean isCC, boolean isBCC) throws SQLException {

        //LOG.info("updateNewETAD() start");

        int result = 0;

        String createQuery = "INSERT INTO emailToAddress (emailId, recipientId, isTo, isCC, isBCC) VALUES (?,?,?,?,?)";

        try ( Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);  PreparedStatement ps = connection.prepareStatement(createQuery, Statement.RETURN_GENERATED_KEYS);) {

            ps.setInt(1, recordNum);
            ps.setInt(2, addressId);
            ps.setBoolean(3, isTo);
            ps.setBoolean(4, isCC);
            ps.setBoolean(5, isBCC);
            
            result += ps.executeUpdate();
        }

        //LOG.info("updateNewETAD() end");

        return result;
    }

    private int updateAttach(EmailBean emailBean, int recordNum) throws SQLException {

        //LOG.info("updateAttach() start");

        int result = 0;
        
        String deleteETATQuery = "DELETE FROM emailToAttachments WHERE emailId = ?";

        try ( Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);  PreparedStatement ps = connection.prepareStatement(deleteETATQuery);) {
            ps.setInt(1, recordNum);
            result += ps.executeUpdate();
        }
        
        for (EmailAttachment attachment : emailBean.email.attachments()) {
            int attachId = findAttachId(attachment);
            if (attachId == -1) {
                result += insertNewAttach(attachment);
                attachId = findAttachId(attachment);
            }
            result += updateNewETAT(recordNum, attachId);
        }

        //LOG.info("updateAttach() end");

        return result;
    }

    private int updateNewETAT(int recordNum, int attachId) throws SQLException {

        //LOG.info("updateNewETAT() start");

        int result = 0;

        String createQuery = "INSERT INTO emailToAttachments (emailId, attachId) VALUES (?,?)";

        try ( Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);  PreparedStatement ps = connection.prepareStatement(createQuery, Statement.RETURN_GENERATED_KEYS);) {

            ps.setInt(1, recordNum);
            ps.setInt(2, attachId);

            result += ps.executeUpdate();
        }

        //LOG.info("updateNewETAT() end");

        return result;
    }

    private int updateETF(EmailBean emailBean, int recordNum) throws SQLException {

        //LOG.info("updateETF() start");

        int result = 0;
        
        String deleteETFQuery = "DELETE FROM emailToFolders WHERE emailId = ?";
        String createQuery = "INSERT INTO emailToFolders (emailId, folderId) VALUES (?,?)";

        try ( Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);  PreparedStatement ps = connection.prepareStatement(deleteETFQuery);) {
            ps.setInt(1, recordNum);
            result += ps.executeUpdate();
        }

        for (String folder : emailBean.getFolders()) {
            int folderId = findFolderId(folder);

            try ( Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);  PreparedStatement ps = connection.prepareStatement(createQuery, Statement.RETURN_GENERATED_KEYS);) {

                ps.setInt(1, recordNum);
                ps.setInt(2, folderId);

                result = ps.executeUpdate();
            }
        }

        //LOG.info("updateETF() end");

        return result;
    }
}
