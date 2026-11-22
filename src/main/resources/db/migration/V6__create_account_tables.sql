CREATE SEQUENCE SEQ_ACCOUNT_NUMBER START WITH 1000000001 INCREMENT BY 1 CACHE 20;

CREATE TABLE ACCOUNT (
                         ID              NUMBER(19) GENERATED ALWAYS AS IDENTITY,
                         ACCOUNT_TYPE    VARCHAR2(10)  NOT NULL,
                         ACCOUNT_NUMBER  VARCHAR2(24)  NOT NULL,
                         CUSTOMER_ID     NUMBER(19)    NOT NULL,
                         CURRENCY        VARCHAR2(3)   NOT NULL,
                         STATUS          VARCHAR2(20)  DEFAULT 'ACTIVE' NOT NULL,
                         BALANCE         NUMBER(19,2)  DEFAULT 0 NOT NULL,
                         OVERDRAFT_LIMIT NUMBER(19,2),
                         INTEREST_RATE   NUMBER(5,4),
                         CREATED_AT      TIMESTAMP     NOT NULL,
                         CREATED_BY      VARCHAR2(100) NOT NULL,
                         UPDATED_AT      TIMESTAMP,
                         UPDATED_BY      VARCHAR2(100),
                         VERSION         NUMBER(19)    DEFAULT 0 NOT NULL,
                         CONSTRAINT PK_ACCOUNT PRIMARY KEY (ID),
                         CONSTRAINT UK_ACCOUNT_NUMBER UNIQUE (ACCOUNT_NUMBER),
                         CONSTRAINT FK_ACCOUNT_CUSTOMER FOREIGN KEY (CUSTOMER_ID) REFERENCES CUSTOMER (ID),
                         CONSTRAINT CK_ACCOUNT_STATUS CHECK (STATUS IN ('ACTIVE', 'BLOCKED', 'CLOSED')),
                         CONSTRAINT CK_ACCOUNT_TYPE CHECK (ACCOUNT_TYPE IN ('CURRENT', 'SAVINGS')),
                         CONSTRAINT CK_ACCOUNT_OVERDRAFT_POSITIVE CHECK (OVERDRAFT_LIMIT IS NULL OR OVERDRAFT_LIMIT >= 0),
    -- Le solde ne peut jamais descendre sous -découvert autorisé, même si le code a un bug
                         CONSTRAINT CK_ACCOUNT_BALANCE CHECK (BALANCE + NVL(OVERDRAFT_LIMIT, 0) >= 0),
    -- Colonnes propres à chaque type : un courant a un découvert, un épargne a un taux
                         CONSTRAINT CK_ACCOUNT_TYPE_FIELDS CHECK (
                             (ACCOUNT_TYPE = 'CURRENT' AND OVERDRAFT_LIMIT IS NOT NULL AND INTEREST_RATE IS NULL)
                                 OR (ACCOUNT_TYPE = 'SAVINGS' AND INTEREST_RATE IS NOT NULL AND OVERDRAFT_LIMIT IS NULL))
);

CREATE INDEX IX_ACCOUNT_CUSTOMER ON ACCOUNT (CUSTOMER_ID);

CREATE TABLE ACCOUNT_MOVEMENT (
                                  ID            NUMBER(19) GENERATED ALWAYS AS IDENTITY,
                                  ACCOUNT_ID    NUMBER(19)    NOT NULL,
                                  MOVEMENT_TYPE VARCHAR2(6)   NOT NULL,
                                  AMOUNT        NUMBER(19,2)  NOT NULL,
                                  BALANCE_AFTER NUMBER(19,2)  NOT NULL,
                                  LABEL         VARCHAR2(200) NOT NULL,
                                  REFERENCE     VARCHAR2(50),
                                  CREATED_AT    TIMESTAMP     NOT NULL,
                                  CONSTRAINT PK_ACCOUNT_MOVEMENT PRIMARY KEY (ID),
                                  CONSTRAINT FK_MOVEMENT_ACCOUNT FOREIGN KEY (ACCOUNT_ID) REFERENCES ACCOUNT (ID),
                                  CONSTRAINT CK_MOVEMENT_TYPE CHECK (MOVEMENT_TYPE IN ('DEBIT', 'CREDIT')),
                                  CONSTRAINT CK_MOVEMENT_AMOUNT CHECK (AMOUNT > 0)
);

CREATE INDEX IX_MOVEMENT_ACCOUNT_DATE ON ACCOUNT_MOVEMENT (ACCOUNT_ID, CREATED_AT);