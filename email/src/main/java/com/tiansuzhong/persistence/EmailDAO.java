package com.tiansuzhong.persistence;

import com.tiansuzhong.properties.EmailBean;
import com.tiansuzhong.properties.MailConfigBean;

import java.sql.SQLException;
import java.util.ArrayList;

/**
 *
 * @author Tian-Su Zhong
 */
public interface EmailDAO {

    // Create
    public int create(EmailBean emailBean) throws SQLException;

    // Read
    public ArrayList<EmailBean> find(String toFind) throws SQLException;

    // Update
    public int update(EmailBean emailBean) throws SQLException;

    // Delete
    public int delete(int ID) throws SQLException;

}
