DROP DATABASE IF EXISTS csci201_finalProject;
CREATE DATABASE csci201_finalProject;
USE csci201_finalProject;

CREATE TABLE users (
  username VARCHAR(255)  NOT NULL,
  password VARCHAR(255)  NOT NULL,
  PRIMARY KEY (username)
);
