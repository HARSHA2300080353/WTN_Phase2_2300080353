CREATE DATABASE IF NOT EXISTS studentservicedb;

CREATE DATABASE IF NOT EXISTS courseservicedb;

CREATE DATABASE IF NOT EXISTS marksservicedb;

SHOW DATABASES WHERE `Database` IN ('studentservicedb' ,'courseservicedb' ,'marksservicedb');
