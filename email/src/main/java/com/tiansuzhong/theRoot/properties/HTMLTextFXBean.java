package com.tiansuzhong.theRoot.properties;

import java.util.Objects;
import javafx.beans.property.StringProperty;

/**
 * 
 * 
 *
 * @author Tian-Su Zhong
 */
public class HTMLTextFXBean {
    private StringProperty message;

    public HTMLTextFXBean(String message) {
        this.message.set(message);
    }

    public HTMLTextFXBean() {
        this("");
    }

    public String getMessage() {
        return message.get();
    }

    public void setMessage(String message) {
        this.message.set(message);
    }
    
    public StringProperty messageProperty() {
        return message;
    }

    @Override
    public int hashCode() {
        int hash = 5;
        hash = 53 * hash + Objects.hashCode(this.message);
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
        final HTMLTextFXBean other = (HTMLTextFXBean) obj;
        if (!Objects.equals(this.message, other.message)) {
            return false;
        }
        return true;
    }
    
    
}
