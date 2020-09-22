package com.tiansuzhong.properties;

public class MailConfigBean {

    private String username;
    private String address;
    private String password;
    private String imapUrl;
    private String smtpUrl;
    private String imapPort;
    private String smtpPort;
    private String mysqlUrl;
    private String mysqlDatabase;
    private String mysqlPort;
    private String mysqlUsername;
    private String mysqlPassword;

    /**
     * Default Constructor
     */
    public MailConfigBean(){
        
        this.username = "";
        this.address = "";
        this.password = "";
        this.imapUrl = "";
        this.smtpUrl = "";
        this.imapPort = "";
        this.smtpPort = "";
        this.mysqlUrl = "";
        this.mysqlDatabase = "";
        this.mysqlPort = "";
        this.mysqlUsername = "";
        this.mysqlPassword = "";
        
    }

    /**
     * Non-default constructor
     * 
     * @param username
     * @param address
     * @param password
     * @param imapUrl
     * @param smtpUrl
     * @param mysqlDatabase
     * @param imapPort
     * @param mysqlUsername
     * @param smtpPort
     * @param mysqlUrl
     * @param mysqlPort
     * @param mysqlPassword
     */
    public MailConfigBean(String username, String address, String password, String imapUrl, String smtpUrl, String imapPort, String smtpPort, String mysqlUrl, String mysqlDatabase, String mysqlPort, String mysqlUsername, String mysqlPassword){
        
        this.username = username;
        this.address = address;
        this.password = password;
        this.imapUrl = imapUrl;
        this.smtpUrl = smtpUrl;
        this.imapPort = imapPort;
        this.smtpPort = smtpPort;
        this.mysqlUrl = mysqlUrl;
        this.mysqlDatabase = mysqlDatabase;
        this.mysqlPort = mysqlPort;
        this.mysqlUsername = mysqlUsername;
        this.mysqlPassword = mysqlPassword;
        
    }

    /**
     * 
     * @return the username
     */
    public final String getUsername() {
        return username;
    }

    /**
     * 
     * @param username
     */
    public final void setUsername(final String username) {
        this.username = username;
    }
    
    /**
     * 
     * @return the address
     */
    public final String getAddress() {
        return address;
    }

    /**
     * 
     * @param address
     */
    public final void setAddress(final String address) {
        this.address = address;
    }
    
    /**
     * 
     * @return the password
     */
    public final String getPassword() {
        return password;
    }

    /**
     * 
     * @param password
     */
    public final void setPassword(final String password) {
        this.password = password;
    }
    
    /**
     * 
     * @return the imapUrl
     */
    public final String getImapUrl() {
        return imapUrl;
    }

    /**
     * 
     * @param imapUrl
     */
    public final void setImapUrl(final String imapUrl) {
        this.imapUrl = imapUrl;
    }
    
    /**
     * 
     * @return the smtpUrl
     */
    public final String getSmtpUrl() {
        return smtpUrl;
    }

    /**
     * 
     * @param smtpUrl
     */
    public final void setSmtpUrl(final String smtpUrl) {
        this.smtpUrl = smtpUrl;
    }
    
    /**
     * 
     * @return the mysqlUrl
     */
    public final String getMysqlUrl() {
        return mysqlUrl;
    }
    
    /**
     * 
     * @param mysqlUrl
     */
    public final void setMysqlUrl(final String mysqlUrl) {
        this.mysqlUrl = mysqlUrl;
    }

    /**
     * 
     * @return the mysqlDatabase
     */
    public final String getMysqlDatabase() {
        return mysqlDatabase;
    }

    /**
     * 
     * @param mysqlDatabase
     */
    public final void setMysqlDatabase(final String mysqlDatabase) {
        this.mysqlDatabase = mysqlDatabase;
    }
    
    /**
     * 
     * @return the mysqlUsername
     */
    public final String getMysqlUsername() {
        return mysqlUsername;
    }

    /**
     * 
     * @param mysqlUsername
     */
    public final void setMysqlUsername(final String mysqlUsername) {
        this.mysqlUsername = mysqlUsername;
    }
    
    /**
     * 
     * @return the mysqlPassword
     */
    public final String getMysqlPassword() {
        return mysqlPassword;
    }

    /**
     * 
     * @param mysqlPassword
     */
    public final void setMysqlPassword(final String mysqlPassword) {
        this.mysqlPassword = mysqlPassword;
    }
    
}
    