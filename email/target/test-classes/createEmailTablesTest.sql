SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS email;
DROP TABLE IF EXISTS addresses;
DROP TABLE IF EXISTS emailToAddress;
DROP TABLE IF EXISTS attachments;
DROP TABLE IF EXISTS emailToAttachments;
DROP TABLE IF EXISTS folders;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE email (
  id int(11) NOT NULL auto_increment,
  fromEmail varchar(320) NOT NULL,
  subject varchar(255),
  sendDate DATE,
  textMessage TEXT,
  htmlMessage TEXT,
  PRIMARY KEY  (ID)
);

CREATE TABLE addresses (
  id int(11) NOT NULL auto_increment,
  address varchar(320) NOT NULL,
  PRIMARY KEY  (ID)
);

CREATE TABLE emailToAddress (
  id int(11) NOT NULL auto_increment,
  emailId int(11) NOT NULL,
  recipientId int(11) NOT NULL,
  isTo BOOLEAN,
  isCC BOOLEAN,
  isBCC BOOLEAN,
  CONSTRAINT fkEmailId FOREIGN KEY (emailId) REFERENCES email(id),
  CONSTRAINT fkRecipientId FOREIGN KEY (recipientId) REFERENCES addresses(id),
  PRIMARY KEY  (ID)
);

CREATE TABLE attachments (
  id int(11) NOT NULL auto_increment,
  CID varchar(255),
  fileName varchar(255),
  attachFile BLOB,
  PRIMARY KEY  (ID)
);

CREATE TABLE emailToAttachments (
  id int(11) NOT NULL auto_increment,
  emailId int(11) NOT NULL,
  attachId int(11) NOT NULL,
  CONSTRAINT fkEmailId FOREIGN KEY (emailId) REFERENCES email(id),
  CONSTRAINT fkAttachId FOREIGN KEY (attachId) REFERENCES attachments(id),
  PRIMARY KEY  (ID)
);

CREATE TABLE folders (
  id int(11) NOT NULL auto_increment,
  folder varchar(255),
  PRIMARY KEY  (ID)
);

CREATE TABLE emailToFolders (
  id int(11) NOT NULL auto_increment,
  emailId int(11) NOT NULL,
  folderId int(11) NOT NULL,
  CONSTRAINT fkEmailId FOREIGN KEY (emailId) REFERENCES email(id),
  CONSTRAINT fkFolderId FOREIGN KEY (folderId) REFERENCES folders(id),
  PRIMARY KEY  (ID)
);

INSERT INTO folders (folder) values
("Inbox"), ("Sent"), ("Drafts"), ("Deleted");

INSERT INTO emailToFolders (emailId, folderId) values
(1, 1);

INSERT INTO email (fromEmail, subject, sendDate, textMessage, htmlMessage, folderId) values
("tiansutest1@gmail.com","subject1","2020-11-11","textMessage1",""),
("tiansutest1@gmail.com","subject1","2020-11-11","textMessage1",""),
("tiansutest1@gmail.com","subject1","2020-11-11","textMessage1",""),
("tiansutest1@gmail.com","subject1","2020-11-11","textMessage1",""),
("tiansutest1@gmail.com","subject1","2020-11-11","textMessage1",""),
("tiansutest1@gmail.com","subject1","2020-11-11","textMessage1",""),
("tiansutest1@gmail.com","subject1","2020-11-11","textMessage1",""),
("tiansutest1@gmail.com","subject1","2020-11-11","textMessage1",""),
("tiansutest1@gmail.com","subject1","2020-11-11","textMessage1",""),
("tiansutest1@gmail.com","subject1","2020-11-11","textMessage1",""),
("tiansutest1@gmail.com","subject1","2020-11-11","textMessage1",""),
("tiansutest1@gmail.com","subject1","2020-11-11","textMessage1",""),
("tiansutest1@gmail.com","subject1","2020-11-11","textMessage1",""),
("tiansutest1@gmail.com","subject1","2020-11-11","textMessage1",""),
("tiansutest1@gmail.com","subject1","2020-11-11","textMessage1",""),
("tiansutest1@gmail.com","subject1","2020-11-11","textMessage1",""),
("tiansutest1@gmail.com","subject1","2020-11-11","textMessage1",""),
("tiansutest1@gmail.com","subject1","2020-11-11","textMessage1",""),
("tiansutest1@gmail.com","subject1","2020-11-11","textMessage1",""),
("tiansutest1@gmail.com","subject1","2020-11-11","textMessage1",""),
("tiansutest1@gmail.com","subject1","2020-11-11","textMessage1",""),
("tiansutest1@gmail.com","subject1","2020-11-11","textMessage1",""),
("tiansutest1@gmail.com","subject1","2020-11-11","textMessage1",""),
("tiansutest1@gmail.com","subject1","2020-11-11","textMessage1",""),
("tiansutest1@gmail.com","subject1","2020-11-11","textMessage1","");

INSERT INTO addresses (address) values
("tiansutest1@gmail.com"), ("tiansutest2@gmail.com"), ("tiansutest3@gmail.com"), ("tiansutest4@gmail.com");

INSERT INTO attachments (attachFile, isEmbedded) values
("", "FreeFall.jpg"), ("WindsorKen180.jpg", "WindsorKen180.jpg");

INSERT INTO emailToAddress (emailId, recipientId) values
(1, 2, TRUE, FALSE, FALSE), (2, 2, TRUE, FALSE, FALSE), (3, 2, TRUE, FALSE, FALSE), 
(4, 2, TRUE, FALSE, FALSE), (5, 2, TRUE, FALSE, FALSE), (6, 2, TRUE, FALSE, FALSE), 
(7, 2, TRUE, FALSE, FALSE), (8, 2, TRUE, FALSE, FALSE), (9, 2, TRUE, FALSE, FALSE), 
(10, 2, TRUE, FALSE, FALSE), (11, 2, TRUE, FALSE, FALSE), (12, 2, TRUE, FALSE, FALSE), 
(13, 2, TRUE, FALSE, FALSE), (14, 2, TRUE, FALSE, FALSE), (15, 2, TRUE, FALSE, FALSE), 
(16, 2, TRUE, FALSE, FALSE), (17, 2, TRUE, FALSE, FALSE), (18, 2, TRUE, FALSE, FALSE), 
(19, 2, TRUE, FALSE, FALSE), (20, 2, TRUE, FALSE, FALSE), (21, 2, TRUE, FALSE, FALSE), 
(22, 2, TRUE, FALSE, FALSE), (23, 2, TRUE, FALSE, FALSE), (24, 2, TRUE, FALSE, FALSE), 
(25, 2, TRUE, FALSE, FALSE);

INSERT INTO emailToAttachments (emailId, attachId) values
(1, 1);

