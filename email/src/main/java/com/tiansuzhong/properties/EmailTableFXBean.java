package com.tiansuzhong.properties;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ListProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleListProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 *
 * @author Tian-Su Zhong
 */
public class EmailTableFXBean {
    private IntegerProperty id;
    private StringProperty from;
    private StringProperty subject;
    private StringProperty sendDate;
    private ListProperty<EmailTableFXBean> emailList;
    
    public EmailTableFXBean(int id, String from, String subject, String sendDate, ObservableList<EmailTableFXBean> emailList) {
        this.id = new SimpleIntegerProperty(id);
        this.from = new SimpleStringProperty(from);
        this.subject = new SimpleStringProperty(subject);
        this.sendDate = new SimpleStringProperty(sendDate);
        this.emailList = new SimpleListProperty(emailList);
    }

    public EmailTableFXBean() {
        this(-1, "", "", "", FXCollections.observableArrayList());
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

    public String getFrom() {
        return from.get();
    }

    public void setFrom(String from) {
        this.from.set(from);
    }

    public StringProperty fromProperty() {
        return from;
    }
    
    public String getSubject() {
        return subject.get();
    }

    public void setSubject(String subject) {
        this.subject.set(subject);
    }

    public StringProperty subjectProperty() {
        return subject;
    }
    
    public String getSendDate() {
        return sendDate.get();
    }

    public void setSendDate(String sendDate) {
        this.sendDate.set(sendDate);
    }

    public StringProperty sendDateProperty() {
        return sendDate;
    }

    public ObservableList<EmailTableFXBean> getEmailList() {
        return emailList.get();
    }

    public void setEmailList(ObservableList<EmailTableFXBean> emailList) {
        this.emailList.set(emailList);
    }

    public ListProperty<EmailTableFXBean> emailListProperty() {
        return emailList;
    }
}
