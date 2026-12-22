CREATE TABLE ACCOUNT_STATEMENT (
                                   ID               NUMBER(19) GENERATED ALWAYS AS IDENTITY,
                                   ACCOUNT_ID       NUMBER(19)    NOT NULL,
                                   ACCOUNT_NUMBER   VARCHAR2(24)  NOT NULL,
                                   CUSTOMER_ID      NUMBER(19)    NOT NULL,
                                   CURRENCY         VARCHAR2(3)   NOT NULL,
                                   PERIOD_YEAR      NUMBER(4)     NOT NULL,
                                   PERIOD_MONTH     NUMBER(2)     NOT NULL,
                                   OPENING_BALANCE  NUMBER(19,2)  NOT NULL,
                                   CLOSING_BALANCE  NUMBER(19,2)  NOT NULL,
                                   TOTAL_CREDITS    NUMBER(19,2)  NOT NULL,
                                   TOTAL_DEBITS     NUMBER(19,2)  NOT NULL,
                                   CREDIT_COUNT     NUMBER(10)    NOT NULL,
                                   DEBIT_COUNT      NUMBER(10)    NOT NULL,
                                   GENERATED_AT     TIMESTAMP     NOT NULL,
                                   JOB_EXECUTION_ID NUMBER(19),
                                   CONSTRAINT PK_ACCOUNT_STATEMENT PRIMARY KEY (ID),
                                   CONSTRAINT FK_STATEMENT_ACCOUNT FOREIGN KEY (ACCOUNT_ID) REFERENCES ACCOUNT (ID),
                                   CONSTRAINT UK_STATEMENT_PERIOD UNIQUE (ACCOUNT_ID, PERIOD_YEAR, PERIOD_MONTH),
                                   CONSTRAINT CK_STATEMENT_MONTH CHECK (PERIOD_MONTH BETWEEN 1 AND 12)
);

CREATE INDEX IX_STATEMENT_PERIOD ON ACCOUNT_STATEMENT (PERIOD_YEAR, PERIOD_MONTH);