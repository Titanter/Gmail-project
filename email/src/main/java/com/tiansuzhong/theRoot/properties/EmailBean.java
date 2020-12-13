package com.tiansuzhong.theRoot.properties;

import java.time.LocalDateTime;
import java.util.ArrayList;
import jodd.mail.Email;

/**
 * 
 *
 * @author Tian-Su Zhong
 */
public class EmailBean {

    private int id;
    private ArrayList<String> folders;
    private LocalDateTime receivedDate;
    public Email email;

    /**
     * Default Constructor
     */
    public EmailBean() {

        this.id = -1;
        this.folders = new ArrayList<>();
        this.receivedDate = LocalDateTime.now();
        this.email = new Email();

    }

    /**
     * Non-default constructor
     *
     * @param id
     * @param folderId
     * @param receivedDate
     * @param email
     */
    public EmailBean(int id, ArrayList<String> folders, LocalDateTime receivedDate, Email email) {

        this.id = id;
        this.folders = folders;
        this.receivedDate = receivedDate;
        this.email = email;

    }

    /**
     *
     * @return the bean id
     */
    public final int getId() {
        return id;
    }

    /**
     *
     * @param id
     */
    public final void setId(final int id) {
        this.id = id;
    }

    /**
     *
     * @return the folder id
     */
    public final ArrayList<String> getFolders() {
        return folders;
    }

    /**
     *
     * @param folderId
     */
    public final void setFolders(final ArrayList<String> folders) {
        this.folders = folders;
    }

    /**
     *
     * @return the received date
     */
    public final LocalDateTime getReceivedDate() {
        return receivedDate;
    }

    /**
     *
     * @param receivedDate
     */
    public final void setReceivedDate(final LocalDateTime receivedDate) {
        this.receivedDate = receivedDate;
    }
}
