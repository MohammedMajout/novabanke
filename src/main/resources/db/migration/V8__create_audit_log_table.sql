CREATE TABLE AUDIT_LOG (
                           ID            NUMBER(19) GENERATED ALWAYS AS IDENTITY,
                           OCCURRED_AT   TIMESTAMP          NOT NULL,
                           ACTOR         VARCHAR2(100 CHAR) NOT NULL,
                           ACTION        VARCHAR2(60 CHAR)  NOT NULL,
                           TARGET        VARCHAR2(100 CHAR),
                           DETAILS       VARCHAR2(500 CHAR),
                           OUTCOME       VARCHAR2(10)       NOT NULL,
                           ERROR_TYPE    VARCHAR2(100 CHAR),
                           ERROR_MESSAGE VARCHAR2(500 CHAR),
                           IP_ADDRESS    VARCHAR2(45),
                           CONSTRAINT PK_AUDIT_LOG PRIMARY KEY (ID),
                           CONSTRAINT CK_AUDIT_OUTCOME CHECK (OUTCOME IN ('SUCCESS', 'FAILURE'))
);

CREATE INDEX IX_AUDIT_OCCURRED_AT ON AUDIT_LOG (OCCURRED_AT);
CREATE INDEX IX_AUDIT_ACTOR_DATE ON AUDIT_LOG (ACTOR, OCCURRED_AT);
CREATE INDEX IX_AUDIT_ACTION_DATE ON AUDIT_LOG (ACTION, OCCURRED_AT);

-- Journal en ajout seul : la base refuse toute modification ou suppression
CREATE OR REPLACE TRIGGER TRG_AUDIT_LOG_IMMUTABLE
BEFORE UPDATE OR DELETE ON AUDIT_LOG
BEGIN
    RAISE_APPLICATION_ERROR(-20001, 'AUDIT_LOG est en ajout seul : modification et suppression interdites');
END;
/