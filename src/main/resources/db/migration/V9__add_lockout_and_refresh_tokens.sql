ALTER TABLE APP_USER ADD (
    FAILED_ATTEMPTS NUMBER(10) DEFAULT 0 NOT NULL,
    LOCKED_UNTIL    TIMESTAMP
);

CREATE TABLE REFRESH_TOKEN (
                               ID             NUMBER(19) GENERATED ALWAYS AS IDENTITY,
                               TOKEN_HASH     VARCHAR2(64) NOT NULL,
                               USER_ID        NUMBER(19)   NOT NULL,
                               FAMILY_ID      VARCHAR2(36) NOT NULL,
                               EXPIRES_AT     TIMESTAMP    NOT NULL,
                               CREATED_AT     TIMESTAMP    NOT NULL,
                               REVOKED_AT     TIMESTAMP,
                               REVOKED_REASON VARCHAR2(20),
                               CONSTRAINT PK_REFRESH_TOKEN PRIMARY KEY (ID),
                               CONSTRAINT UK_REFRESH_TOKEN_HASH UNIQUE (TOKEN_HASH),
                               CONSTRAINT FK_REFRESH_TOKEN_USER FOREIGN KEY (USER_ID) REFERENCES APP_USER (ID),
                               CONSTRAINT CK_REFRESH_REASON CHECK (REVOKED_REASON IS NULL OR REVOKED_REASON IN
                                                                                             ('ROTATED', 'LOGOUT', 'LOGOUT_ALL', 'REUSE_DETECTED', 'USER_INACTIVE')),
    -- Un jeton révoqué a toujours une date ET un motif
                               CONSTRAINT CK_REFRESH_REVOKED CHECK (
                                   (REVOKED_AT IS NULL AND REVOKED_REASON IS NULL)
                                       OR (REVOKED_AT IS NOT NULL AND REVOKED_REASON IS NOT NULL))
);

CREATE INDEX IX_REFRESH_TOKEN_USER ON REFRESH_TOKEN (USER_ID);
CREATE INDEX IX_REFRESH_TOKEN_FAMILY ON REFRESH_TOKEN (FAMILY_ID);
CREATE INDEX IX_REFRESH_TOKEN_EXPIRES ON REFRESH_TOKEN (EXPIRES_AT);