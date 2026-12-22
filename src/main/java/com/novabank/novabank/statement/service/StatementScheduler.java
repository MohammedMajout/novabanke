package com.novabank.novabank.statement.service;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.YearMonth;

@Component
@ConditionalOnProperty(name = "novabank.statement.scheduler.enabled", havingValue = "true", matchIfMissing = true)

public class StatementScheduler {

    private static final Logger log = LoggerFactory.getLogger(StatementScheduler.class);

    private final StatementJobService jobService;

    public StatementScheduler(StatementJobService jobService) {
        this.jobService = jobService;
    }

    @Scheduled(cron = "${novabank.statement.scheduler.cron:0 0 2 1 * *}", zone = "Africa/Casablanca")
    public void generateLastMonthStatements() {
        String period = YearMonth.now().minusMonths(1).toString();   // ex. "2026-10"
        try {
            jobService.launch(period, "scheduler");
        } catch (RuntimeException e) {
            // Un scheduler ne doit jamais mourir : on journalise et on continue
            log.error("Lancement automatique des relevés {} impossible : {}", period, e.getMessage());
        }
    }
}
