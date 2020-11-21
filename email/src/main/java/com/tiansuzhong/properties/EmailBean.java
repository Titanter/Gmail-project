package com.tiansuzhong.properties;

import java.time.LocalDateTime;
import jodd.mail.Email;

/**
 *
 * @author Tian-Su Zhong
 */
public class EmailBean {

    private int id;
    private int folderId;
    private LocalDateTime receivedDate;
    public Email email;

    /**
     * Default Constructor
     */
    public EmailBean() {

        this.id = -1;
        this.folderId = -1;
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
    public EmailBean(int id, int folderId, LocalDateTime receivedDate, Email email) {

        this.id = id;
        this.folderId = folderId;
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
    public final int getFolderId() {
        return folderId;
    }

    /**
     *
     * @param folderId
     */
    public final void setFolderId(final int folderId) {
        this.folderId = folderId;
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
