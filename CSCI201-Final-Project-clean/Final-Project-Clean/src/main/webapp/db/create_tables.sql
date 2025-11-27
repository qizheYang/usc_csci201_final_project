DROP DATABASE csci201_final;
CREATE DATABASE csci201_final;
USE csci201_final;

CREATE TABLE User (
    userID INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    firstName VARCHAR(255),
    lastName VARCHAR(255),
    lastLoginTime DATETIME
);
CREATE TABLE Group_ (
    groupID INT AUTO_INCREMENT PRIMARY KEY,
    groupName VARCHAR(255) NOT NULL,
    creatorID INT,
    FOREIGN KEY (creatorID) REFERENCES User(userID) ON DELETE SET NULL
);

CREATE TABLE User_Group (
    userID INT,
    groupID INT,
    PRIMARY KEY (userID, groupID),
    FOREIGN KEY (userID) REFERENCES User(userID) ON DELETE CASCADE,
    FOREIGN KEY (groupID) REFERENCES Group_(groupID) ON DELETE CASCADE
);

CREATE TABLE Project (
    projectId INT AUTO_INCREMENT PRIMARY KEY,
    ownerId INT NOT NULL,
    title VARCHAR(255) NOT NULL,
    FOREIGN KEY (ownerId) REFERENCES User(userId)
);

CREATE TABLE TravelPlan (
    travelPlanID INT AUTO_INCREMENT PRIMARY KEY,
    groupID INT,
    ownerID INT,
    projectId INT,
    planTitle VARCHAR(255) NOT NULL,
    location TEXT,
    planDescription TEXT,
    dateCreated DATETIME DEFAULT CURRENT_TIMESTAMP,
    costEstimate TEXT,
    finalizedStatus TINYINT DEFAULT 0,
    FOREIGN KEY (groupID) REFERENCES Group_(groupID) ON DELETE CASCADE,
    FOREIGN KEY (ownerID) REFERENCES User(userID) ON DELETE SET NULL,
	FOREIGN KEY (projectId) REFERENCES Project(projectId) ON DELETE SET NULL
);


CREATE TABLE Comment (
    commentID INT AUTO_INCREMENT PRIMARY KEY,
    travelPlanID INT,
    userID INT,
    commentText TEXT NOT NULL,
    commentDate DATETIME DEFAULT CURRENT_TIMESTAMP,
    targetField VARCHAR(255),
    FOREIGN KEY (travelPlanID) REFERENCES TravelPlan(travelPlanID) ON DELETE CASCADE,
    FOREIGN KEY (userID) REFERENCES User(userID) ON DELETE SET NULL
);

CREATE TABLE Poll (
    pollID INT AUTO_INCREMENT PRIMARY KEY,
    creatorID INT,
    travelPlanID INT,
    pollTitle VARCHAR(255) NOT NULL,
    pollDescription TEXT,
    creationDate DATETIME DEFAULT CURRENT_TIMESTAMP,
    endDate DATETIME,
    isActive TINYINT DEFAULT 1,
    FOREIGN KEY (creatorID) REFERENCES User(userID) ON DELETE SET NULL,
    FOREIGN KEY (travelPlanID) REFERENCES TravelPlan(travelPlanID) ON DELETE CASCADE
);

CREATE TABLE PollOption (
    optionID INT AUTO_INCREMENT PRIMARY KEY,
    pollID INT,
    optionText TEXT NOT NULL,
    relatedItemID INT,
    relatedItemType VARCHAR(255),
    FOREIGN KEY (pollID) REFERENCES Poll(pollID) ON DELETE CASCADE
);

CREATE TABLE Vote (
    voteID INT AUTO_INCREMENT PRIMARY KEY,
    pollID INT,
    optionID INT,
    userID INT,
    voteDate DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (pollID) REFERENCES Poll(pollID) ON DELETE CASCADE,
    FOREIGN KEY (optionID) REFERENCES PollOption(optionID) ON DELETE CASCADE,
    FOREIGN KEY (userID) REFERENCES User(userID) ON DELETE CASCADE
);

CREATE TABLE Friendship (
    userID1 INT,
    userID2 INT,
    friendshipStatus VARCHAR(50) NOT NULL,
    requestDate DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (userID1, userID2),
    FOREIGN KEY (userID1) REFERENCES User(userID) ON DELETE CASCADE,
    FOREIGN KEY (userID2) REFERENCES User(userID) ON DELETE CASCADE
);