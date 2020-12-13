package com.tiansuzhong.theRoot.persistence;

import com.tiansuzhong.theRoot.properties.EmailBean;
import com.tiansuzhong.theRoot.properties.EmailTableFXBean;
import com.tiansuzhong.theRoot.properties.FolderTreeFXBean;

import java.sql.SQLException;
import java.util.ArrayList;
import javafx.collections.ObservableList;

/**
 * 
 * Persistence class template
 *
 * @author Tian-Su Zhong
 */
public interface EmailDAO {

    // Create
    public int create(EmailBean emailBean) throws SQLException;

    // Read
    public ArrayList<EmailBean> find(String toFind) throws SQLException;
    
    public ObservableList<EmailTableFXBean> findByFolder(String toFind) throws SQLException;
    
    public ObservableList<EmailTableFXBean> findAllEmails() throws SQLException;
    
    public ObservableList<FolderTreeFXBean> findAllFolders() throws SQLException;

    // Update
    public int update(EmailBean emailBean) throws SQLException;

    // Delete
    public int delete(int ID) throws SQLException;

}
