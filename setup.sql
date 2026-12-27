-- Run once as the MySQL root user. Demo password only.
CREATE DATABASE IF NOT EXISTS bankdb;
CREATE USER IF NOT EXISTS 'bank'@'localhost' IDENTIFIED BY 'bank123';
GRANT ALL ON bankdb.* TO 'bank'@'localhost';
