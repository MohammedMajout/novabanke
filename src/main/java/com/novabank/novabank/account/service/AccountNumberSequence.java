package com.novabank.novabank.account.service;

import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class AccountNumberSequence {
    private final JdbcTemplate jdbc;
    private final String sql;

    public AccountNumberSequence(JdbcTemplate jdbc, Environment environment) {
        this.jdbc = jdbc;
        String url = environment.getProperty("spring.datasource.url", "");
        this.sql = url.contains("postgresql")
                ? "SELECT nextval('seq_account_number')"
                : "SELECT SEQ_ACCOUNT_NUMBER.NEXTVAL FROM DUAL";
    }

    public long next() {
        Long value = jdbc.queryForObject(sql, Long.class);
        if (value == null) {
            throw new IllegalStateException("Séquence de numéro de compte indisponible");
        }
        return value;
    }
}
