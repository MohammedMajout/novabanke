package com.novabank.novabank.statement.batch;



import org.springframework.batch.core.job.parameters.InvalidJobParametersException;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersValidator;

import java.time.YearMonth;
import java.time.format.DateTimeParseException;

public class StatementPeriodValidator implements JobParametersValidator {
    @Override
    public void validate(JobParameters parameters) throws InvalidJobParametersException {
        String period = parameters == null ? null : parameters.getString("period");
        if (period == null) {
            throw new InvalidJobParametersException("Le paramètre 'period' (AAAA-MM) est obligatoire");
        }
        YearMonth ym;
        try {
            ym = YearMonth.parse(period);
        } catch (DateTimeParseException e) {
            throw new InvalidJobParametersException("Période invalide : " + period + " (format attendu AAAA-MM)");
        }
        if (!ym.isBefore(YearMonth.now())) {
            throw new InvalidJobParametersException(
                    "Le mois " + period + " n'est pas terminé : seules les périodes passées sont autorisées");
        }
    }
}
