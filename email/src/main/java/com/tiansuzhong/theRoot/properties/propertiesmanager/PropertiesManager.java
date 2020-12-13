package com.tiansuzhong.theRoot.properties.propertiesmanager;

import com.tiansuzhong.theRoot.properties.MailConfigFXBean;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import static java.nio.file.Files.newInputStream;
import static java.nio.file.Files.newOutputStream;
import java.nio.file.Path;
import static java.nio.file.Paths.get;
import java.util.Properties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Example of a class to manage properties
 *
 * @author Tian-Su Zhong
 *
 */
public class PropertiesManager {
    // Real programmers use logging, not System.out.println
    private final static Logger LOG = LoggerFactory.getLogger(PropertiesManager.class);
    
    /**
     * Updates a MailConfigFXBean object with the contents of the properties file
     *
     * @param mailConfigFXBean
     * @param path
     * @param propFileName
     * @return
     * @throws java.io.IOException
     */
    public final boolean loadTextProperties(final MailConfigFXBean mailConfigFXBean, final String path, final String propFileName) throws IOException {

        boolean found = false;
        Properties prop = new Properties();

        Path txtFile = get(path, propFileName + ".properties");

        // File must exist
        if (Files.exists(txtFile)) {
            try ( InputStream propFileStream = newInputStream(txtFile);) {
                prop.load(propFileStream);
            }

            mailConfigFXBean.setUserName(prop.getProperty("userName"));
            mailConfigFXBean.setEmailAddress(prop.getProperty("emailAddress"));
            mailConfigFXBean.setMailPassword(prop.getProperty("mailPassword"));
            mailConfigFXBean.setImapURL(prop.getProperty("imapURL"));
            mailConfigFXBean.setSmtpURL(prop.getProperty("smtpURL"));
            mailConfigFXBean.setImapPort(prop.getProperty("imapPort"));
            mailConfigFXBean.setSmtpPort(prop.getProperty("smtpPort"));
            mailConfigFXBean.setMysqlURL(prop.getProperty("mysqlURL"));
            mailConfigFXBean.setMysqlDatabase(prop.getProperty("mysqlDatabase"));
            mailConfigFXBean.setMysqlPort(prop.getProperty("mysqlPort"));
            mailConfigFXBean.setMysqlUser(prop.getProperty("mysqlUser"));
            mailConfigFXBean.setMysqlPassword(prop.getProperty("mysqlPassword"));

            found = true;
        }
        return found;
    }

    /**
     * Creates a plain text properties file based on the parameters
     *
     * @param path Must exist, will not be created
     * @param propFileName Name of the properties file
     * @param mailConfigFXBean The bean to store into the properties
     * @throws IOException
     */
    public final void writeTextProperties(final String path, final String propFileName, final MailConfigFXBean mailConfigFXBean) throws IOException {

        Properties prop = new Properties();

        prop.setProperty("userName", mailConfigFXBean.getUserName());
        prop.setProperty("emailAddress", mailConfigFXBean.getEmailAddress());
        prop.setProperty("mailPassword", mailConfigFXBean.getMailPassword());
        prop.setProperty("imapURL", mailConfigFXBean.getImapURL());
        prop.setProperty("smtpURL", mailConfigFXBean.getSmtpURL());
        prop.setProperty("imapPort", mailConfigFXBean.getImapPort());
        prop.setProperty("smtpPort", mailConfigFXBean.getSmtpPort());
        prop.setProperty("mysqlURL", mailConfigFXBean.getMysqlURL());
        prop.setProperty("mysqlDatabase", mailConfigFXBean.getMysqlDatabase());
        prop.setProperty("mysqlPort", mailConfigFXBean.getMysqlPort());
        prop.setProperty("mysqlUser", mailConfigFXBean.getMysqlUser());
        prop.setProperty("mysqlPassword", mailConfigFXBean.getMysqlPassword());

        Path txtFile = get(path, propFileName + ".properties");

        // Creates the file or if file exists it is truncated to length of zero
        // before writing
        try ( OutputStream propFileStream = newOutputStream(txtFile)) {
            prop.store(propFileStream, "SMTP Properties");
        }
      
    }
}
