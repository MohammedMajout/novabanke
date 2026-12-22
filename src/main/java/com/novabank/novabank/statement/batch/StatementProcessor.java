package com.novabank.novabank.statement.batch;


import com.novabank.novabank.statement.entity.AccountStatement;
import com.novabank.novabank.statement.repository.AccountStatementRepository;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.YearMonth;
import java.util.List;

@Component
@StepScope
public class StatementProcessor implements ItemProcessor<AccountRef, AccountStatement> {
    private static final String SQL_TOTALS = """
            SELECT COALESCE(SUM(CASE WHEN MOVEMENT_TYPE = 'CREDIT' THEN AMOUNT END), 0) AS TOTAL_CREDITS,
                   COALESCE(SUM(CASE WHEN MOVEMENT_TYPE = 'DEBIT'  THEN AMOUNT END), 0) AS TOTAL_DEBITS,
                   COUNT(CASE WHEN MOVEMENT_TYPE = 'CREDIT' THEN 1 END) AS CREDIT_COUNT,
                   COUNT(CASE WHEN MOVEMENT_TYPE = 'DEBIT'  THEN 1 END) AS DEBIT_COUNT
              FROM ACCOUNT_MOVEMENT
             WHERE ACCOUNT_ID = :id AND CREATED_AT >= :from AND CREATED_AT < :to
            """;

    private static final String SQL_BALANCE_BEFORE = """
            SELECT BALANCE_AFTER FROM ACCOUNT_MOVEMENT
             WHERE ACCOUNT_ID = :id AND CREATED_AT < :from
             ORDER BY CREATED_AT DESC, ID DESC FETCH FIRST 1 ROWS ONLY
            """;

    private static final String SQL_LAST_BALANCE_IN_PERIOD = """
            SELECT BALANCE_AFTER FROM ACCOUNT_MOVEMENT
             WHERE ACCOUNT_ID = :id AND CREATED_AT >= :from AND CREATED_AT < :to
             ORDER BY CREATED_AT DESC, ID DESC FETCH FIRST 1 ROWS ONLY
            """;

    private record Totals(BigDecimal credits, BigDecimal debits, int creditCount, int debitCount) {
    }

    private final NamedParameterJdbcTemplate jdbc;
    private final AccountStatementRepository statements;
    private final YearMonth period;
    private final Long jobExecutionId;
    private final Timestamp from;
    private final Timestamp to;

    public StatementProcessor(NamedParameterJdbcTemplate jdbc,
                              AccountStatementRepository statements,
                              @Value("#{jobParameters['period']}") String period,
                              @Value("#{stepExecution.jobExecutionId}") Long jobExecutionId) {
        this.jdbc = jdbc;
        this.statements = statements;
        this.period = YearMonth.parse(period);
        this.jobExecutionId = jobExecutionId;
        this.from = Timestamp.valueOf(this.period.atDay(1).atStartOfDay());
        this.to = Timestamp.valueOf(this.period.plusMonths(1).atDay(1).atStartOfDay());
    }

    /**
     * @return le relevé à écrire, ou null pour FILTRER le compte (pas d'erreur, juste « rien à faire »)
     */
    @Override
    public AccountStatement process(AccountRef account) {
        // 1. Déjà généré ? (reprise, ou relevé créé par un autre moyen) -> on filtre
        if (statements.existsByAccountIdAndPeriodYearAndPeriodMonth(
                account.id(), period.getYear(), period.getMonthValue())) {
            return null;
        }

        // 2. Totaux du mois
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", account.id()).addValue("from", from).addValue("to", to);
        Totals totals = jdbc.queryForObject(SQL_TOTALS, params, (rs, i) -> new Totals(
                rs.getBigDecimal("TOTAL_CREDITS"), rs.getBigDecimal("TOTAL_DEBITS"),
                rs.getInt("CREDIT_COUNT"), rs.getInt("DEBIT_COUNT")));

        // 3. Aucun mouvement ce mois-là -> pas de relevé
        if (totals.creditCount() + totals.debitCount() == 0) {
            return null;
        }

        // 4. Soldes d'ouverture et de clôture, lus dans le registre des mouvements
        BigDecimal opening = firstBalance(SQL_BALANCE_BEFORE, params);
        BigDecimal closing = firstBalance(SQL_LAST_BALANCE_IN_PERIOD, params);

        // 5. Contrôle d'intégrité : ouverture + crédits - débits doit être égal à la clôture
        BigDecimal expected = opening.add(totals.credits()).subtract(totals.debits());
        if (expected.compareTo(closing) != 0) {
            throw new StatementInconsistencyException("Compte " + account.accountNumber()
                    + " : solde attendu " + expected + " mais dernier solde enregistré " + closing);
        }

        return AccountStatement.of(account.id(), account.accountNumber(), account.customerId(),
                account.currency(), period, opening, closing, totals.credits(), totals.debits(),
                totals.creditCount(), totals.debitCount(), jobExecutionId);
    }

    private BigDecimal firstBalance(String sql, MapSqlParameterSource params) {
        List<BigDecimal> rows = jdbc.query(sql, params, (rs, i) -> rs.getBigDecimal(1));
        return rows.isEmpty() ? BigDecimal.ZERO : rows.get(0);
    }
}
