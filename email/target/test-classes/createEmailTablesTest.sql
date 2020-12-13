USE emaildbtest;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS email;
DROP TABLE IF EXISTS addresses;
DROP TABLE IF EXISTS emailToAddress;
DROP TABLE IF EXISTS attachments;
DROP TABLE IF EXISTS emailToAttachments;
DROP TABLE IF EXISTS folders;
DROP TABLE IF EXISTS emailToFolders;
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
  CONSTRAINT fkETADEmailId FOREIGN KEY (emailId) REFERENCES email(id) ON DELETE CASCADE,
  CONSTRAINT fkETADRecipientId FOREIGN KEY (recipientId) REFERENCES addresses(id) ON DELETE CASCADE,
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
  CONSTRAINT fkETATEmailId FOREIGN KEY (emailId) REFERENCES email(id) ON DELETE CASCADE,
  CONSTRAINT fkETATAttachId FOREIGN KEY (attachId) REFERENCES attachments(id) ON DELETE CASCADE,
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
  CONSTRAINT fkETFEmailId FOREIGN KEY (emailId) REFERENCES email(id) ON DELETE CASCADE,
  CONSTRAINT fkETFFolderId FOREIGN KEY (folderId) REFERENCES folders(id) ON DELETE CASCADE,
  PRIMARY KEY  (ID)
);

INSERT INTO email (fromEmail, subject, sendDate, textMessage, htmlMessage) values
("tiansutest1@gmail.com","subject1","2020-11-11","textMessage1",""),
("tiansutest1@gmail.com","subject2","2020-11-11","textMessage1",""),
("tiansutest1@gmail.com","subject3","2020-11-11","textMessage1",""),
("tiansutest1@gmail.com","subject4","2020-11-11","textMessage1",""),
("tiansutest1@gmail.com","subject1","2020-11-11","textMessage1",""),
("tiansutest1@gmail.com","subject2","2020-11-11","textMessage1",""),
("tiansutest1@gmail.com","subject3","2020-11-11","textMessage1",""),
("tiansutest1@gmail.com","subject4","2020-11-11","textMessage1",""),
("tiansutest1@gmail.com","subject1","2020-11-11","textMessage1",""),
("tiansutest1@gmail.com","subject2","2020-11-11","textMessage1",""),
("tiansutest1@gmail.com","subject3","2020-11-11","textMessage1",""),
("tiansutest1@gmail.com","subject4","2020-11-11","textMessage1",""),
("tiansutest1@gmail.com","subject1","2020-11-11","textMessage1",""),
("tiansutest1@gmail.com","subject2","2020-11-11","textMessage1",""),
("tiansutest1@gmail.com","subject3","2020-11-11","textMessage1",""),
("tiansutest1@gmail.com","subject4","2020-11-11","textMessage1",""),
("tiansutest1@gmail.com","subject1","2020-11-11","textMessage1",""),
("tiansutest1@gmail.com","subject2","2020-11-11","textMessage1",""),
("tiansutest1@gmail.com","subject3","2020-11-11","textMessage1",""),
("tiansutest1@gmail.com","subject4","2020-11-11","textMessage1",""),
("tiansutest1@gmail.com","subject1","2020-11-11","textMessage1",""),
("tiansutest1@gmail.com","subject2","2020-11-11","textMessage1",""),
("tiansutest1@gmail.com","subject3","2020-11-11","textMessage1",""),
("tiansutest1@gmail.com","subject4","2020-11-11","textMessage1",""),
("tiansutest1@gmail.com","subject5","2020-11-11","textMessage1","");

INSERT INTO addresses (address) values
("tiansutest1@gmail.com"), ("tiansutest2@gmail.com"), ("tiansutest3@gmail.com"), ("tiansutest4@gmail.com");

INSERT INTO emailToAddress (emailId, recipientId, isTo, isCC, isBCC) values
(1, 2, TRUE, FALSE, FALSE), (2, 2, TRUE, FALSE, FALSE), (3, 3, TRUE, FALSE, FALSE), 
(4, 4, TRUE, FALSE, FALSE), (5, 2, TRUE, FALSE, FALSE), (6, 2, TRUE, FALSE, FALSE), 
(7, 3, TRUE, FALSE, FALSE), (8, 4, TRUE, FALSE, FALSE), (9, 2, TRUE, FALSE, FALSE), 
(10, 2, TRUE, FALSE, FALSE), (11, 3, TRUE, FALSE, FALSE), (12, 4, TRUE, FALSE, FALSE), 
(13, 2, TRUE, FALSE, FALSE), (14, 2, TRUE, FALSE, FALSE), (15, 3, TRUE, FALSE, FALSE), 
(16, 4, TRUE, FALSE, FALSE), (17, 2, TRUE, FALSE, FALSE), (18, 2, TRUE, FALSE, FALSE), 
(19, 3, TRUE, FALSE, FALSE), (20, 4, TRUE, FALSE, FALSE), (21, 2, TRUE, FALSE, FALSE), 
(22, 2, TRUE, FALSE, FALSE), (23, 3, TRUE, FALSE, FALSE), (24, 4, TRUE, FALSE, FALSE), 
(25, 2, TRUE, FALSE, FALSE);

INSERT INTO attachments (CID, fileName, attachFile) values
("", "FreeFall.jpg", NULL), ("WindsorKen180.jpg", "WindsorKen180.jpg", NULL);

INSERT INTO emailToAttachments (emailId, attachId) values
(1, 1), (2, 2), (3, 1), (4, 2), (5, 1), (6, 2), (7, 1), (8, 2), (9, 1), (10, 2), 
(11, 1), (12, 2), (13, 1), (14, 2), (15, 1);

INSERT INTO folders (folder) values
("Inbox"), ("Sent"), ("Drafts"), ("Deleted");

INSERT INTO emailToFolders (emailId, folderId) values
(1, 1), (2, 2), (3, 3), (4, 4), (5, 1), (6, 2), (7, 3), (8, 4), (9, 1), (10, 2), 
(11, 3), (12, 4), (13, 1), (14, 2), (15, 3), (16, 4), (17, 1), (18, 2), (19, 3), (20, 4), 
(21, 1), (22, 2), (23, 3), (24, 4), (25, 1);

