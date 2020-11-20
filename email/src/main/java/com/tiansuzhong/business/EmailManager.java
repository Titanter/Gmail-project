package com.tiansuzhong.business;

import com.tiansuzhong.properties.MailConfigBean;
import com.tiansuzhong.persistence.EmailDAO;
import com.tiansuzhong.persistence.EmailDAOImpl;

import java.sql.SQLException;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 *
 * @author Tian-Su Zhong
 */
public class EmailManager {
    private final static Logger LOG = LoggerFactory.getLogger(EmailManager.class);

    private final EmailDAO emailDAO;

    /**
     * Constructor
     */
    public EmailManager() {
        super();
        emailDAO = new EmailDAOImpl();
    }

    /**
     * This method retrieves all the records and returns them as a string so
     * that the string can be displayed in the UI
     *
     * @return String containing all the emails
     */
    public String retrieveEmail() {

        StringBuilder sb = new StringBuilder();

        List<MailConfigBean> data;
        try {
            data = emailDAO.findAll();
            data.stream().forEach((fd) -> {
                sb.append(fd.toString()).append("\n");
            });
        } catch (SQLException e) {
            LOG.error("Error retrieving records: ", e.getCause());
            sb.append("\nSQL Error " + e.getMessage());
        }
        return sb.toString();
    }
}
