DROP DATABASE IF EXISTS emaildbtest;
CREATE DATABASE emaildbtest;

USE emaildbtest;

DROP USER IF EXISTS userdbtest@localhost;
CREATE USER userdbtest@'localhost' IDENTIFIED BY 'dawson';
GRANT ALL ON emaildbtest.* TO userdbtest@'localhost';

FLUSH PRIVILEGES;
