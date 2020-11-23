package com.tiansuzhong.persistence;

import com.tiansuzhong.properties.EmailBean;
import java.io.File;
import java.io.StringReader;

import java.sql.*;
import java.util.*;
import javax.sql.rowset.serial.SerialBlob;
import jodd.mail.EmailAddress;
import jodd.mail.EmailAttachment;
import jodd.mail.EmailMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 *
 * @author Tian-Su Zhong
 */
public class EmailDAOImpl implements EmailDAO {

    private final static Logger LOG = LoggerFactory.getLogger(EmailDAOImpl.class);

    // This information should be coming from a Properties file
    private final static String URL = "jdbc:mysql://localhost:3306/emaildbtest?characterEncoding=UTF-8&autoReconnect=true&zeroDateTimeBehavior=CONVERT_TO_NULL&useSSL=false&allowPublicKeyRetrieval=true&useTimezone=true&serverTimezone=UTC";
    private final static String USER = "root";
    private final static String PASSWORD = "dawson";

    /**
     * Retrieve one record from the given table based on the primary key
     *
     * @param id
     * @return The MailConfigBean object
     * @throws java.sql.SQLException
     */
    @Override
    public ArrayList<EmailBean> find(String toFind) throws SQLException {

        ArrayList<EmailBean> results = new ArrayList<>();

        String selectQuery = "SELECT E.id, E.fromEmail, E.subject, E.sendDate, E.textMessage, E.htmlMessage "
                + "FROM email E "
                + "JOIN emailToAddress USING (emailId) "
                + "JOIN addresses AD USING (recipientId) "
                + "WHERE E.subject = ? OR WHERE AD.address = ?";

        try ( Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);  PreparedStatement pStatement = connection.prepareStatement(selectQuery);) {

            pStatement.setString(1, toFind);
            pStatement.setString(2, toFind);

            try ( ResultSet resultSet = pStatement.executeQuery()) {
                while (resultSet.next()) {
                    results.add(createEmailData(resultSet));
                    LOG.info("Found " + toFind + "?: " + (createEmailData(resultSet) != null));
                }
            }
        }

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

        return emailBean;
    }

    private EmailBean setEmailFolders(EmailBean emailBean) throws SQLException {

        int emailId = emailBean.getId();
        ArrayList<String> folders = new ArrayList<>();

        String selectQuery = "SELECT F.folder "
                + "FROM folder F "
                + "JOIN emailToFolders USING (folderId) "
                + "JOIN email E USING (emailId) "
                + "WHERE E.id = ?";

        try ( Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);  PreparedStatement pStatement = connection.prepareStatement(selectQuery);) {

            pStatement.setInt(1, emailId);

            try ( ResultSet resultSet = pStatement.executeQuery()) {
                while (resultSet.next()) {
                    folders.add(resultSet.getString("F.folder"));
                    //LOG.info("Found " + toFind + "?: " + (createEmailData(resultSet) != null));
                }
            }
        }

        emailBean.setFolders(folders);

        return emailBean;
    }

    private EmailBean setEmailRecipients(EmailBean emailBean) throws SQLException {
        int emailId = emailBean.getId();
        ArrayList<String> to = new ArrayList<>();
        ArrayList<String> cc = new ArrayList<>();
        ArrayList<String> bcc = new ArrayList<>();
        String address = "";

        String selectQuery = "SELECT A.address, ETAD.isTo, ETAD.isCC, ETAD.isBCC "
                + "FROM adresses A "
                + "JOIN emailToAddress ETAD USING (recipientId) "
                + "JOIN email E USING (emailId) "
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
                    //LOG.info("Found " + toFind + "?: " + (createEmailData(resultSet) != null));
                }
            }
        }

        String[] toArray = to.toArray(new String[0]);
        String[] ccArray = cc.toArray(new String[0]);
        String[] bccArray = bcc.toArray(new String[0]);

        emailBean.email.to(toArray);
        emailBean.email.cc(ccArray);
        emailBean.email.bcc(bccArray);

        return emailBean;
    }

    private EmailBean setEmailAttach(EmailBean emailBean) throws SQLException {
        int emailId = emailBean.getId();

        String selectQuery = "SELECT A.CID, A.fileName, A.attachFile "
                + "FROM attachments A "
                + "JOIN emailToAttachments USING (attachId) "
                + "JOIN email E USING (emailId) "
                + "WHERE E.id = ?";

        try ( Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);  PreparedStatement pStatement = connection.prepareStatement(selectQuery);) {

            pStatement.setInt(1, emailId);

            try ( ResultSet resultSet = pStatement.executeQuery()) {
                while (resultSet.next()) {
                    String name = resultSet.getString("A.fileName");
                    String cid = resultSet.getString("A.CID");
                    byte[] blob = resultSet.getBytes("A.attachFile");

                    if (cid.equals(name)) {
                        emailBean.email.embeddedAttachment(EmailAttachment.with().contentId(cid));
                        emailBean.email.embeddedAttachment(EmailAttachment.with().name(name));
                        emailBean.email.embeddedAttachment(EmailAttachment.with().content(blob));
                    } else {
                        emailBean.email.attachment(EmailAttachment.with().contentId(cid));
                        emailBean.email.attachment(EmailAttachment.with().name(name));
                        emailBean.email.attachment(EmailAttachment.with().content(blob));
                    }

                    //do something with the blob?
                    //LOG.info("Found " + toFind + "?: " + (createEmailData(resultSet) != null));
                }
            }
        }

        return emailBean;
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
                LOG.debug("New record ID is " + recordNum);
            }
        }
        LOG.info("# of records created : " + result);

        result += insertAddresses(emailBean, recordNum);
        result += insertAttach(emailBean, recordNum);
        result += insertNewETF(emailBean, recordNum);

        return result;
    }

    private int insertAddresses(EmailBean emailBean, int recordNum) throws SQLException {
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

        LOG.info("# of records created : " + result);

        return result;
    }

    private int findAddressId(String toFind) throws SQLException {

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

        return result;
    }

    private int insertNewAddress(String address) throws SQLException {
        int result;

        String createQuery = "INSERT INTO addresses (address) VALUES (?)";

        try ( Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);  PreparedStatement ps = connection.prepareStatement(createQuery, Statement.RETURN_GENERATED_KEYS);) {

            ps.setString(1, address);

            result = ps.executeUpdate();
        }

        return result;
    }

    private int insertNewETAD(int recordNum, int addressId, boolean isTo, boolean isCC, boolean isBCC) throws SQLException {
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

        return result;
    }

    private int insertAttach(EmailBean emailBean, int recordNum) throws SQLException {
        int result = 0;

        for (EmailAttachment attachment : emailBean.email.attachments()) {
            int attachId = findAttachId(attachment);
            if (attachId == -1) {
                result += insertNewAttach(attachment);
                attachId = findAttachId(attachment);
            }
            result += insertNewETAT(recordNum, attachId);
        }

        LOG.info("# of records created : " + result);

        return result;
    }

    private int findAttachId(EmailAttachment attachment) throws SQLException {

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

        return result;
    }

    private int insertNewAttach(EmailAttachment attachment) throws SQLException {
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

        return result;
    }

    private int insertNewETAT(int recordNum, int attachId) throws SQLException {
        int result;

        String createQuery = "INSERT INTO emailToAttachments (emailId, attachId) VALUES (?,?)";

        try ( Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);  PreparedStatement ps = connection.prepareStatement(createQuery, Statement.RETURN_GENERATED_KEYS);) {

            ps.setInt(1, recordNum);
            ps.setInt(2, attachId);

            result = ps.executeUpdate();
        }

        return result;
    }

    private int insertNewETF(EmailBean emailBean, int recordNum) throws SQLException {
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

        LOG.info("# of records created : " + result);

        return result;
    }

    private int findFolderId(String folder) throws SQLException {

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

        int result;

        String deleteQuery = "DELETE FROM email WHERE ID = ?";

        try ( Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);  PreparedStatement ps = connection.prepareStatement(deleteQuery);) {
            ps.setInt(1, id);
            result = ps.executeUpdate();
        }
        LOG.info("# of records deleted : " + result);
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

        int result;

        String updateQuery = "UPDATE email SET fromEmail=?, subject=?, sendDate=?, textMessage=?, htmlMessage=? WHERE id = ?";

        try ( Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);  PreparedStatement ps = connection.prepareStatement(updateQuery);) {

            ps.setString(1, emailBean.email.from().toString());
            ps.setString(2, emailBean.email.subject());
            ps.setTimestamp(3, new Timestamp(emailBean.email.sentDate().getTime()));
            //ps.setClob(4, setPSCLOB(emailBean.email));
            //ps.setClob(5, setPSCLOB(emailBean.email));

            result = ps.executeUpdate();
        }
        LOG.info("# of records updated : " + result);
        return result;
    }
}
