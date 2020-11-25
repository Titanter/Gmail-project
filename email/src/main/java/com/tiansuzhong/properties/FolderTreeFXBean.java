package com.tiansuzhong.properties;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.StringProperty;
import javafx.beans.property.ListProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.SimpleListProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 *
 * @author Tian-Su Zhong
 */
public class FolderTreeFXBean {

    private IntegerProperty id;
    private StringProperty folderName;
    private ListProperty<FolderTreeFXBean> folderList;

    public FolderTreeFXBean(int id, String folderName, ObservableList<FolderTreeFXBean> folderList) {
        this.id = new SimpleIntegerProperty(id);
        this.folderName = new SimpleStringProperty(folderName);
        this.folderList = new SimpleListProperty(folderList);
    }

    public FolderTreeFXBean() {
        this(-1, "", FXCollections.observableArrayList());
    }

    public int getId() {
        return id.get();
    }

    public void setId(int id) {
        this.id.set(id);
    }

    public IntegerProperty idProperty() {
        return id;
    }

    public String getFolderName() {
        return folderName.get();
    }

    public void setFolderName(String folderName) {
        this.folderName.set(folderName);
    }

    public StringProperty folderNameProperty() {
        return folderName;
    }

    public ObservableList<FolderTreeFXBean> getFolderList() {
        return folderList.get();
    }

    public void setFolderList(ObservableList<FolderTreeFXBean> folderList) {
        this.folderList.set(folderList);
    }

    public ListProperty<FolderTreeFXBean> folderListProperty() {
        return folderList;
    }

}
