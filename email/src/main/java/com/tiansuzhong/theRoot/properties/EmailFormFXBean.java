package com.tiansuzhong.theRoot.properties;

import java.util.Objects;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

/**
 * 
 *
 * @author Tian-Su Zhong
 */
public class EmailFormFXBean {
    private StringProperty to;
    private StringProperty cc;
    private StringProperty bcc;
    private StringProperty subject;

    public EmailFormFXBean(String to, String cc, String bcc, String subject) {
        this.to = new SimpleStringProperty(to);
        this.cc = new SimpleStringProperty(cc);
        this.bcc = new SimpleStringProperty(bcc);
        this.subject = new SimpleStringProperty(subject);
    }

    public EmailFormFXBean() {
        this("", "", "", "");
    }

    public String getTo() {
        return to.get();
    }

    public void setTo(String to) {
        this.to.set(to);
    }
    
    public StringProperty toProperty() {
        return to;
    }

    public String getCC() {
        return cc.get();
    }

    public void setCC(String cc) {
        this.cc.set(cc);
    }
    
    public StringProperty CCProperty() {
        return cc;
    }

    public String getBCC() {
        return bcc.get();
    }

    public void setBCC(String bcc) {
        this.bcc.set(bcc);
    }
    
    public StringProperty BCCProperty() {
        return bcc;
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

    @Override
    public String toString() {
        return "EmailFormFXBean{" + "to=" + to + ", cc=" + cc + ", bcc=" + bcc + ", subject=" + subject + '}';
    }

    @Override
    public int hashCode() {
        int hash = 5;
        hash = 19 * hash + Objects.hashCode(this.to);
        hash = 19 * hash + Objects.hashCode(this.cc);
        hash = 19 * hash + Objects.hashCode(this.bcc);
        hash = 19 * hash + Objects.hashCode(this.subject);
        return hash;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        final EmailFormFXBean other = (EmailFormFXBean) obj;
        if (!Objects.equals(this.to, other.to)) {
            return false;
        }
        if (!Objects.equals(this.cc, other.cc)) {
            return false;
        }
        if (!Objects.equals(this.bcc, other.bcc)) {
            return false;
        }
        if (!Objects.equals(this.subject, other.subject)) {
            return false;
        }
        return true;
    }
    
}
