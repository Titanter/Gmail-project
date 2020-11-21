package com.tiansuzhong.persistence;

import com.tiansuzhong.properties.EmailBean;
import com.tiansuzhong.properties.MailConfigBean;

import java.sql.*;
import java.util.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 *
 * @author Tian-Su Zhong
 */
public class EmailDAOImpl implements EmailDAO {

    private final static Logger LOG = LoggerFactory.getLogger(EmailDAOImpl.class);

    // This information should be coming from a Properties file
    private final static String URL = "jdbc:mysql://localhost:3306?characterEncoding=UTF-8&autoReconnect=true&zeroDateTimeBehavior=CONVERT_TO_NULL&useSSL=false&allowPublicKeyRetrieval=true&useTimezone=true&serverTimezone=UTC";
    private final static String USER = "userdbtest";
    private final static String PASSWORD = "Kirbylol7";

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
                if (resultSet.next()) {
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

        //emailBean = setEmailFolders(emailBean);
        //emailBean = setEmailRecipients(emailBean);
        //emailBean = setEmailAttach(emailBean);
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
        String createQuery = "INSERT INTO email (fromEmail, subject, sendDate, textMessage, htmlMessage) VALUES (?,?,?,?,?)";

        try ( Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);  PreparedStatement ps = connection.prepareStatement(createQuery, Statement.RETURN_GENERATED_KEYS);) {

            fillPreparedStatementForEmail(ps, emailBean);
            result = ps.executeUpdate();

            try ( ResultSet rs = ps.getGeneratedKeys();) {
                int recordNum = -1;
                if (rs.next()) {
                    recordNum = rs.getInt(1);
                }
                emailBean.setId(recordNum);
                LOG.debug("New record ID is " + recordNum);
            }
        }
        LOG.info("# of records created : " + result);

        //result += insertAddresses(emailBean);
        //result += insertAttach(emailBean);
        return result;
    }

    /**
     * Add the fields from a emailBean object to the PreparedString on behalf of
     * the create/insert method
     *
     * @param ps
     * @param emailBean
     * @throws SQLException
     */
    private void fillPreparedStatementForEmail(PreparedStatement ps, EmailBean emailBean) throws SQLException {
        ps.setString(1, emailBean.email.from().toString());
        ps.setString(2, emailBean.email.subject());
        ps.setTimestamp(3, new Timestamp(emailBean.email.sentDate().getTime()));
        //ps.setClob(4, setPSCLOB(emailBean.email));
        //ps.setClob(5, setPSCLOB(emailBean.email));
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
