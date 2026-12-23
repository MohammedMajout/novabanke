package com.novabank.novabank.account.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class AccountNumberSequence {
    private final JdbcTemplate jdbc;

    public AccountNumberSequence(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public long next() {
        Long value = jdbc.queryForObject("SELECT SEQ_ACCOUNT_NUMBER.NEXTVAL FROM DUAL", Long.class);
        if (value == null) {
            throw new IllegalStateException("Séquence de numéro de compte indisponible");
        }
        return value;
    }
}
