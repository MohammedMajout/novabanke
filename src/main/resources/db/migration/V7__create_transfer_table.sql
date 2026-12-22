CREATE TABLE TRANSFER (
                          ID                  NUMBER(19) GENERATED ALWAYS AS IDENTITY,
                          IDEMPOTENCY_KEY     VARCHAR2(64)  NOT NULL,
                          FROM_CUSTOMER_ID    NUMBER(19)    NOT NULL,
                          FROM_ACCOUNT_ID     NUMBER(19)    NOT NULL,
                          TO_ACCOUNT_ID       NUMBER(19)    NOT NULL,
                          FROM_ACCOUNT_NUMBER VARCHAR2(24)  NOT NULL,
                          TO_ACCOUNT_NUMBER   VARCHAR2(24)  NOT NULL,
                          AMOUNT              NUMBER(19,2)  NOT NULL,
                          CURRENCY            VARCHAR2(3)   NOT NULL,
                          LABEL               VARCHAR2(100),
                          STATUS              VARCHAR2(20)  NOT NULL,
                          REVIEW_REASON       VARCHAR2(500),
                          REJECTION_REASON    VARCHAR2(500),
                          REVIEWED_BY         VARCHAR2(100),
                          REVIEWED_AT         TIMESTAMP,
                          EXECUTED_AT         TIMESTAMP,
                          CREATED_AT          TIMESTAMP     NOT NULL,
                          CREATED_BY          VARCHAR2(100) NOT NULL,
                          UPDATED_AT          TIMESTAMP,
                          UPDATED_BY          VARCHAR2(100),
                          VERSION             NUMBER(19)    DEFAULT 0 NOT NULL,
                          CONSTRAINT PK_TRANSFER PRIMARY KEY (ID),
    -- Une clé d'idempotence est unique PAR client : deux clients peuvent utiliser la même chaîne
                          CONSTRAINT UK_TRANSFER_IDEMPOTENCY UNIQUE (FROM_CUSTOMER_ID, IDEMPOTENCY_KEY),
                          CONSTRAINT FK_TRANSFER_CUSTOMER FOREIGN KEY (FROM_CUSTOMER_ID) REFERENCES CUSTOMER (ID),
                          CONSTRAINT FK_TRANSFER_FROM_ACCOUNT FOREIGN KEY (FROM_ACCOUNT_ID) REFERENCES ACCOUNT (ID),
                          CONSTRAINT FK_TRANSFER_TO_ACCOUNT FOREIGN KEY (TO_ACCOUNT_ID) REFERENCES ACCOUNT (ID),
                          CONSTRAINT CK_TRANSFER_STATUS CHECK (STATUS IN ('PENDING_REVIEW', 'COMPLETED', 'REJECTED')),
                          CONSTRAINT CK_TRANSFER_AMOUNT CHECK (AMOUNT > 0),
                          CONSTRAINT CK_TRANSFER_DIFFERENT_ACCOUNTS CHECK (FROM_ACCOUNT_ID <> TO_ACCOUNT_ID)
);

CREATE INDEX IX_TRANSFER_CUSTOMER_DATE ON TRANSFER (FROM_CUSTOMER_ID, CREATED_AT);
CREATE INDEX IX_TRANSFER_FROM_ACCOUNT_DATE ON TRANSFER (FROM_ACCOUNT_ID, CREATED_AT);
CREATE INDEX IX_TRANSFER_TO_ACCOUNT ON TRANSFER (TO_ACCOUNT_ID);
CREATE INDEX IX_TRANSFER_STATUS ON TRANSFER (STATUS);