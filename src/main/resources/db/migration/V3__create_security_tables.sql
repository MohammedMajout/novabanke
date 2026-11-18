CREATE TABLE APP_ROLE (
                          ID    NUMBER(19) GENERATED ALWAYS AS IDENTITY,
                          NAME  VARCHAR2(30) NOT NULL,
                          CONSTRAINT PK_APP_ROLE PRIMARY KEY (ID),
                          CONSTRAINT UK_APP_ROLE_NAME UNIQUE (NAME)
);

CREATE TABLE APP_USER (
                          ID            NUMBER(19) GENERATED ALWAYS AS IDENTITY,
                          USERNAME      VARCHAR2(50)  NOT NULL,
                          EMAIL         VARCHAR2(150) NOT NULL,
                          PASSWORD_HASH VARCHAR2(100) NOT NULL,
                          STATUS        VARCHAR2(20)  DEFAULT 'ACTIVE' NOT NULL,
                          CUSTOMER_ID   NUMBER(19),
                          CREATED_AT    TIMESTAMP     NOT NULL,
                          CREATED_BY    VARCHAR2(100) NOT NULL,
                          UPDATED_AT    TIMESTAMP,
                          UPDATED_BY    VARCHAR2(100),
                          VERSION       NUMBER(19)    DEFAULT 0 NOT NULL,
                          CONSTRAINT PK_APP_USER PRIMARY KEY (ID),
                          CONSTRAINT UK_APP_USER_USERNAME UNIQUE (USERNAME),
                          CONSTRAINT UK_APP_USER_EMAIL UNIQUE (EMAIL),
                          CONSTRAINT CK_APP_USER_STATUS CHECK (STATUS IN ('ACTIVE', 'DISABLED', 'LOCKED'))
);

CREATE TABLE APP_USER_ROLE (
                               USER_ID NUMBER(19) NOT NULL,
                               ROLE_ID NUMBER(19) NOT NULL,
                               CONSTRAINT PK_APP_USER_ROLE PRIMARY KEY (USER_ID, ROLE_ID),
                               CONSTRAINT FK_AUR_USER FOREIGN KEY (USER_ID) REFERENCES APP_USER (ID),
                               CONSTRAINT FK_AUR_ROLE FOREIGN KEY (ROLE_ID) REFERENCES APP_ROLE (ID)
);

CREATE INDEX IX_AUR_ROLE ON APP_USER_ROLE (ROLE_ID);