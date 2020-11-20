package com.tiansuzhong.persistence;

import com.tiansuzhong.properties.MailConfigBean;

import java.sql.SQLException;
import java.util.List;

/**
 *
 * @author Tian-Su Zhong
 */
public interface EmailDAO {
    // Create
    public int create(MailConfigBean mailBean) throws SQLException;

    // Read
    public List<MailConfigBean> findAll() throws SQLException;

    public MailConfigBean findID(int id) throws SQLException;

    // Update
    public int update(MailConfigBean mailBean) throws SQLException;

    // Delete
    public int delete(int ID) throws SQLException;
}
