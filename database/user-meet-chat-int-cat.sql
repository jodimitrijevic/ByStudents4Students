-- DROP TABLES
DROP TABLE IF EXISTS "UserInterest";
DROP TABLE IF EXISTS "UserRating";
DROP TABLE IF EXISTS "Interest";
DROP TABLE IF EXISTS "InterestCategory";
DROP TABLE IF EXISTS "MeetingUser";
DROP TABLE IF EXISTS "MeetingRequestUser";
DROP TABLE IF EXISTS "ChatUserRead";
DROP TABLE IF EXISTS "Chat";
DROP TABLE IF EXISTS "AppNotification";
DROP TABLE IF EXISTS "BlockedUsers";
DROP TABLE IF EXISTS "Meeting";
DROP TABLE IF EXISTS "User";
DROP TABLE IF EXISTS "UserReport";
DROP TABLE IF EXISTS "BlockedIdentity";

------------------------------------------------------------
-- INTEREST CATEGORY
------------------------------------------------------------
CREATE TABLE "InterestCategory" (
    "ID" INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    "Name" VARCHAR(255) NOT NULL
);

INSERT INTO "InterestCategory" ("Name")
VALUES 
    ('Akademska Interesovanja'),
    ('Tipovi Aktivnosti'),
    ('Stil Učenja/Druženja');

------------------------------------------------------------
-- INTEREST
------------------------------------------------------------
CREATE TABLE "Interest" (
    "ID" INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    "Name" VARCHAR(255) NOT NULL,
    "InterestCategoryID" INT NOT NULL,

    CONSTRAINT fk_interest_category
        FOREIGN KEY ("InterestCategoryID")
        REFERENCES "InterestCategory" ("ID")
);

-- Academic Interests (FK = 1)
INSERT INTO "Interest" ("Name", "InterestCategoryID")
VALUES
    ('Matematika', 1),
    ('Informatika', 1),
    ('Fizika', 1),
    ('Hemija', 1),
    ('Ekologija', 1),
    ('Pedagogija', 1),
    ('Vaspitanje', 1),
    ('Rad Sa Decom', 1),
    ('Mašinstvo', 1),
    ('Elektrotehnika', 1),
    ('Veterina', 1),
    ('Medicina', 1),
    ('Biologija', 1),
    ('Ekonomija', 1),
    ('Menadžment', 1),
    ('Poljoprivreda', 1),
    ('Pravo', 1),
    ('Sport', 1),
    ('Fizičko Vaspitanje', 1);

-- Activity Types (FK = 2)
INSERT INTO "Interest" ("Name", "InterestCategoryID")
VALUES
    ('Učenje', 2),
    ('Projekat', 2),
    ('Druženje', 2),
    ('Kafa', 2),
    ('Bioskop', 2),
    ('Sportska Aktivnost', 2);

-- Learning/Social Style (FK = 3)
INSERT INTO "Interest" ("Name", "InterestCategoryID")
VALUES
    ('Mala Grupa', 3),
    ('Velika Grupa', 3),
    ('Jedan Na Jedan', 3),
    ('Online', 3),
    ('Uživo', 3);

------------------------------------------------------------
-- USER
------------------------------------------------------------
CREATE TABLE "User" (
    "ID" INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    "FirstName" VARCHAR(255),
    "LastName" VARCHAR(255),
    "Email" VARCHAR(255) NOT NULL,
    "PasswordHash" VARCHAR(255),
    "FacultyID" INT,
    "UniversityID" INT,
    "StudyProgramID" INT,
    "StudyLevel" VARCHAR(255),
    "StudyYear" INT,
    "Gender" VARCHAR(50),
    "ProfileImage" VARCHAR(500),
    "ReportCount" INT DEFAULT 0,
    "Rating1" REAL,
    "Rating2" REAL,
    "Rating3" REAL,
    "Status" VARCHAR(100),
    "Activated" BOOLEAN NOT NULL DEFAULT FALSE,
    "RefreshToken" VARCHAR(500),
    "RefreshTokenExpiryTime" TIMESTAMP,
	"TotalRatings" INTEGER NOT NULL DEFAULT 0,
	"FcmToken" VARCHAR(500) NULL,
    "IsBanned" BOOLEAN NOT NULL DEFAULT FALSE,
    "Latitude" DOUBLE PRECISION NULL,
    "Longitude" DOUBLE PRECISION NULL,

    CONSTRAINT fk_user_university
        FOREIGN KEY ("UniversityID")
        REFERENCES "University" ("ID"),

    CONSTRAINT fk_user_faculty
        FOREIGN KEY ("FacultyID")
        REFERENCES "Faculty" ("ID"),
        
    CONSTRAINT fk_user_studyprogram
        FOREIGN KEY ("StudyProgramID")
        REFERENCES "StudyProgram" ("ID")
);

------------------------------------------------------------
-- USER INTEREST (Many-to-Many)
------------------------------------------------------------
CREATE TABLE "UserInterest" (
    "UserID" INT NOT NULL,
    "InterestID" INT NOT NULL,

    PRIMARY KEY ("UserID", "InterestID"),

    CONSTRAINT fk_ui_user
        FOREIGN KEY ("UserID")
        REFERENCES "User" ("ID")
        ON DELETE CASCADE,

    CONSTRAINT fk_ui_interest
        FOREIGN KEY ("InterestID")
        REFERENCES "Interest" ("ID")
        ON DELETE CASCADE
);

------------------------------------------------------------
-- BlockedIdentity
------------------------------------------------------------

CREATE TABLE "BlockedIdentity" (
    "ID" INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    "Email" VARCHAR(255),
    "EmailDomain" VARCHAR(255),
    "UserID" INT,
    "Reason" VARCHAR(255),
    "BlockedAt" TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


------------------------------------------------------------
-- USER REPORT
------------------------------------------------------------

CREATE TABLE "UserReport" (
    "ID" INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    "ReporterUserID" INT NOT NULL,
    "ReportedUserID" INT NOT NULL,
    "Reason" VARCHAR(255),
    "Description" TEXT,
    "CreatedAt" TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_reporter_user
        FOREIGN KEY ("ReporterUserID")
        REFERENCES "User" ("ID")
        ON DELETE CASCADE,

    CONSTRAINT fk_reported_user
        FOREIGN KEY ("ReportedUserID")
        REFERENCES "User" ("ID")
        ON DELETE CASCADE,

    CONSTRAINT uq_unique_report
        UNIQUE ("ReporterUserID", "ReportedUserID")
);


------------------------------------------------------------
-- MEETING
------------------------------------------------------------
CREATE TABLE "Meeting" (
    "ID" INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    "Title" VARCHAR(255) NOT NULL,
    "ActivityTypeID" INT NOT NULL,
    "SubjectID" INT,
    "Gender" VARCHAR(50) NOT NULL,
    "TimeFrom" TIME NOT NULL,
    "TimeTo" TIME NOT NULL,
    "Date" DATE NOT NULL,
    "Location" VARCHAR(255) NOT NULL,
	"GroupType" VARCHAR(50) NOT NULL,
    "ParticipantCount" INT NOT NULL,
    "Type" VARCHAR(50) NOT NULL,
    "UserID" INT NOT NULL,

    CONSTRAINT fk_meeting_user
        FOREIGN KEY ("UserID")
        REFERENCES "User" ("ID")
        ON DELETE CASCADE,

    CONSTRAINT fk_meeting_subject
        FOREIGN KEY ("SubjectID")
        REFERENCES "Subject" ("ID")
        ON DELETE SET NULL
);


------------------------------------------------------------
-- MEETING USER (Many-to-Many)
------------------------------------------------------------
CREATE TABLE "MeetingUser" (
    "MeetingID" INT NOT NULL,
    "UserID" INT NOT NULL,

    PRIMARY KEY ("MeetingID", "UserID"),

    CONSTRAINT fk_mu_meeting
        FOREIGN KEY ("MeetingID")
        REFERENCES "Meeting" ("ID")
        ON DELETE CASCADE,

    CONSTRAINT fk_mu_user
        FOREIGN KEY ("UserID")
        REFERENCES "User" ("ID")
        ON DELETE CASCADE
);

------------------------------------------------------------
-- MEETING REQUEST USER
------------------------------------------------------------
CREATE TABLE "MeetingRequestUser" (
    "MeetingID" INT NOT NULL,
    "UserID" INT NOT NULL,

    PRIMARY KEY ("MeetingID", "UserID"),

    CONSTRAINT fk_mru_meeting
        FOREIGN KEY ("MeetingID")
        REFERENCES "Meeting" ("ID")
        ON DELETE CASCADE,

    CONSTRAINT fk_mru_user
        FOREIGN KEY ("UserID")
        REFERENCES "User" ("ID")
        ON DELETE CASCADE
);

------------------------------------------------------------
-- CHAT
------------------------------------------------------------
CREATE TABLE "Chat" (
    "ID" INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    "MeetingID" INT NOT NULL,
    "UserID" INT NOT NULL,
    "Text" TEXT NOT NULL,
    "Timestamp" TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
	"IsDeleted" BOOLEAN NOT NULL DEFAULT FALSE,

    CONSTRAINT fk_chat_meeting
        FOREIGN KEY ("MeetingID")
        REFERENCES "Meeting" ("ID")
        ON DELETE CASCADE,

    CONSTRAINT fk_chat_user
        FOREIGN KEY ("UserID")
        REFERENCES "User" ("ID")
        ON DELETE CASCADE
);
CREATE INDEX idx_chat_meeting ON "Chat"("MeetingID", "Timestamp");
------------------------------------------------------------
-- ChatUserRead
------------------------------------------------------------
CREATE TABLE "ChatUserRead" (
    "ID" INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    "UserID" INT NOT NULL,
    "MeetingID" INT NOT NULL,
    "LastReadMessageID" INT NOT NULL,
    "LastReadAt" TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_chatuserread_user
        FOREIGN KEY ("UserID")
        REFERENCES "User" ("ID")
        ON DELETE CASCADE,

    CONSTRAINT fk_chatuserread_meeting
        FOREIGN KEY ("MeetingID")
        REFERENCES "Meeting" ("ID")
        ON DELETE CASCADE,

    CONSTRAINT fk_chatuserread_message
        FOREIGN KEY ("LastReadMessageID")
        REFERENCES "Chat" ("ID")
        ON DELETE CASCADE,

    CONSTRAINT uq_chatuserread_user_meeting
        UNIQUE ("UserID", "MeetingID")
);

CREATE INDEX idx_chatuserread_user_meeting ON "ChatUserRead"("UserID", "MeetingID");
CREATE INDEX idx_chatuserread_meeting ON "ChatUserRead"("MeetingID");
------------------------------------------------------------
-- BlockedUsers
------------------------------------------------------------



CREATE TABLE "BlockedUsers" (
    "BlockerUserId" INT NOT NULL,
    "BlockedUserId" INT NOT NULL,
    CONSTRAINT PK_BlockedUsers PRIMARY KEY ("BlockerUserId", "BlockedUserId"),
    CONSTRAINT FK_BlockedUsers_Blocker 
        FOREIGN KEY ("BlockerUserId")
        REFERENCES "User"("ID")
        ON DELETE CASCADE,

    CONSTRAINT "FK_BlockedUsers_Blocked" 
        FOREIGN KEY ("BlockedUserId")
        REFERENCES "User"("ID")
        ON DELETE CASCADE
);

------------------------------------------------------------
-- UserRating
------------------------------------------------------------

CREATE TABLE "UserRating" (
    "Id" SERIAL PRIMARY KEY,
    "RatedUserId" INTEGER NOT NULL,
    "RaterUserId" INTEGER NOT NULL,
    "MeetingId" INTEGER NOT NULL,
    "CommunicationQuality" INTEGER NOT NULL CHECK ("CommunicationQuality" BETWEEN 1 AND 5),
    "AccuracyAndReliability" INTEGER NOT NULL CHECK ("AccuracyAndReliability" BETWEEN 1 AND 5),
    "TeamWork" INTEGER NOT NULL CHECK ("TeamWork" BETWEEN 1 AND 5),
    "CreatedAt" TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    -- Foreign keys
    CONSTRAINT "FK_UserRating_RatedUser" FOREIGN KEY ("RatedUserId") 
        REFERENCES "User"("ID") ON DELETE RESTRICT,
    CONSTRAINT "FK_UserRating_RaterUser" FOREIGN KEY ("RaterUserId") 
        REFERENCES "User"("ID") ON DELETE RESTRICT,
    CONSTRAINT "FK_UserRating_Meeting" FOREIGN KEY ("MeetingId") 
        REFERENCES "Meeting"("ID") ON DELETE CASCADE,
    
    -- Unique constraint
    CONSTRAINT "UQ_UserRating_MeetingUserPair" 
        UNIQUE ("MeetingId", "RatedUserId", "RaterUserId")
);



------------------------------------------------------------
-- AppNotification
------------------------------------------------------------
CREATE TABLE "AppNotification" (
    "ID" INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    "ReceiverID" INT NOT NULL,     
    "SenderID" INT NOT NULL,       
    "MeetingID" INT NULL,          
    "Title" VARCHAR(255) NOT NULL, 
    "Message" TEXT NOT NULL,
    "Type" VARCHAR(50) NOT NULL,  
    "IsRead" BOOLEAN DEFAULT FALSE,
    "IsActioned" BOOLEAN DEFAULT FALSE,
    "CreatedAt" TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_notification_receiver FOREIGN KEY ("ReceiverID") REFERENCES "User" ("ID") ON DELETE CASCADE,
    CONSTRAINT fk_notification_sender FOREIGN KEY ("SenderID") REFERENCES "User" ("ID") ON DELETE SET NULL,
    CONSTRAINT fk_notification_meeting FOREIGN KEY ("MeetingID") REFERENCES "Meeting" ("ID") ON DELETE CASCADE
);