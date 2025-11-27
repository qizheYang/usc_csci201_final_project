USE csci201_final;
INSERT INTO User (userID, username, password, firstName, lastName, lastLoginTime)
VALUES (1, 'user1', 'pass1', 'first1', 'last1', '2025-04-10 10:00:00');
INSERT INTO User (userID, username, password, firstName, lastName, lastLoginTime)
VALUES (2, 'user2', 'pass2', 'first2', 'last2', '2025-04-11 15:30:00');

INSERT INTO Group_ (groupID, groupName, creatorID)
VALUES (1, 'group1', 1);
INSERT INTO Group_ (groupID, groupName, creatorID)
VALUES (2, 'group2', 2);

INSERT INTO User_Group (userID, groupID)
VALUES (1, 1);
INSERT INTO User_Group (userID, groupID)
VALUES (2, 1);

INSERT INTO TravelPlan (travelPlanID, groupID, ownerID, planTitle, location, planDescription, dateCreated, costEstimate, finalizedStatus)
VALUES (1, 1, 1, 'TravelPlan1', 'location1', 'plan1Description', '2025-04-01 09:00:00', '1223', 0);
INSERT INTO TravelPlan (travelPlanID, groupID, ownerID, planTitle, location, planDescription, dateCreated, costEstimate, finalizedStatus)
VALUES (2, 2, 2, 'TravelPlan2', 'location2', 'plan2Description', '2025-04-05 14:00:00', '1225', 1);

INSERT INTO Comment (commentID, travelPlanID, userID, commentText, commentDate, targetField)
VALUES (1, 1, 2, 'commentText1', '2025-04-02 10:15:00', 'targetField1');
INSERT INTO Comment (commentID, travelPlanID, userID, commentText, commentDate, targetField)
VALUES (2, 2, 1, 'commentText2', '2025-04-06 16:30:00', 'targetField2');

INSERT INTO Poll (pollID, creatorID, travelPlanID, pollTitle, pollDescription, creationDate, endDate, isActive)
VALUES (1, 1, 1, 'Poll1', 'pollDescription1', '2025-04-03 11:00:00', '2025-04-10 11:00:00', 1);
INSERT INTO Poll (pollID, creatorID, travelPlanID, pollTitle, pollDescription, creationDate, endDate, isActive)
VALUES (2, 2, 2, 'Poll2', 'pollDescription1', '2025-04-07 13:00:00', '2025-04-14 13:00:00', 1);

INSERT INTO PollOption (optionID, pollID, optionText, relatedItemID, relatedItemType)
VALUES (1, 1, 'pollOptionText1', 1, 'relatedItemType1');
INSERT INTO PollOption (optionID, pollID, optionText, relatedItemID, relatedItemType)
VALUES (2, 1, 'pollOptionText2', NULL, 'relatedItemType2');

INSERT INTO PollOption (optionID, pollID, optionText, relatedItemID, relatedItemType)
VALUES (3, 2, 'pollOptionText3', NULL, 'relatedItemType3');

INSERT INTO Vote (voteID, pollID, optionID, userID, voteDate)
VALUES (1, 1, 1, 1, '2025-04-04 09:30:00');
INSERT INTO Vote (voteID, pollID, optionID, userID, voteDate)
VALUES (2, 2, 3, 2, '2025-04-08 14:45:00');

INSERT INTO Friendship (userID1, userID2, friendshipStatus, requestDate)
VALUES (1, 2, 'ACCEPTED', '2025-04-01 08:00:00');
INSERT INTO Friendship (userID1, userID2, friendshipStatus, requestDate)
VALUES (2, 1, 'ACCEPTED', '2025-04-01 08:05:00');