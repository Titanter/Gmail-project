package com.tiansuzhong.persistence;

import com.tiansuzhong.properties.EmailBean;
import com.tiansuzhong.properties.EmailTableFXBean;
import com.tiansuzhong.properties.FolderTreeFXBean;

import java.sql.SQLException;
import java.util.ArrayList;
import javafx.collections.ObservableList;

/**
 *
 * @author Tian-Su Zhong
 */
public interface EmailDAO {

    // Create
    public int create(EmailBean emailBean) throws SQLException;

    // Read
    public ArrayList<EmailBean> find(String toFind) throws SQLException;
    
    public ObservableList<EmailTableFXBean> findAllEmails() throws SQLException;
    
    public ObservableList<FolderTreeFXBean> findAllFolders() throws SQLException;

    // Update
    public int update(EmailBean emailBean) throws SQLException;

    // Delete
    public int delete(int ID) throws SQLException;

}
