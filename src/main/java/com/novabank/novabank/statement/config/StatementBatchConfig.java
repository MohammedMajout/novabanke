package com.novabank.novabank.statement.config;

import com.novabank.novabank.statement.batch.*;
import com.novabank.novabank.statement.entity.AccountStatement;
import jakarta.persistence.EntityManagerFactory;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.infrastructure.item.database.JdbcCursorItemReader;
import org.springframework.batch.infrastructure.item.database.JdbcPagingItemReader;
import org.springframework.batch.infrastructure.item.database.JpaItemWriter;
import org.springframework.batch.infrastructure.item.database.Order;
import org.springframework.batch.infrastructure.item.database.builder.JdbcCursorItemReaderBuilder;
import org.springframework.batch.infrastructure.item.database.builder.JdbcPagingItemReaderBuilder;
import org.springframework.batch.infrastructure.item.database.builder.JpaItemWriterBuilder;
import org.springframework.batch.infrastructure.item.file.FlatFileItemWriter;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemWriterBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

import javax.sql.DataSource;

import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.launch.support.TaskExecutorJobLauncher;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.dao.TransientDataAccessException;
import org.springframework.transaction.PlatformTransactionManager;


@Configuration
public class StatementBatchConfig {
    @Bean
    @Primary
    public JobLauncher asyncJobLauncher(JobRepository jobRepository) throws Exception {
        TaskExecutorJobLauncher launcher = new TaskExecutorJobLauncher();
        launcher.setJobRepository(jobRepository);
        launcher.setTaskExecutor(new SimpleAsyncTaskExecutor("statement-batch-"));
        launcher.afterPropertiesSet();
        return launcher;
    }

    @Bean
    public Job monthlyStatementJob(JobRepository jobRepository,
                                   Step generateStatementsStep,
                                   Step exportStatementsStep,
                                   StatementJobListener listener) {
        return new JobBuilder("monthlyStatementJob", jobRepository)
                .validator(new StatementPeriodValidator())
                .listener(listener)
                .start(generateStatementsStep)
                .next(exportStatementsStep)            // exécuté seulement si l'étape 1 est COMPLETED
                .build();
    }

    @Bean
    @StepScope
    public JdbcPagingItemReader<AccountRef> accountReader(DataSource dataSource) throws Exception {
        return new JdbcPagingItemReaderBuilder<AccountRef>()
                .name("accountReader")
                .dataSource(dataSource)
                .selectClause("SELECT ID, ACCOUNT_NUMBER, CUSTOMER_ID, CURRENCY")
                .fromClause("FROM ACCOUNT")
                .sortKeys(Map.of("ID", Order.ASCENDING))
                .pageSize(100)
                .rowMapper((rs, rowNum) -> new AccountRef(
                        rs.getLong("ID"),
                        rs.getString("ACCOUNT_NUMBER"),
                        rs.getLong("CUSTOMER_ID"),
                        rs.getString("CURRENCY")))
                .build();
    }

    @Bean
    public Step generateStatementsStep(JobRepository jobRepository,
                                       PlatformTransactionManager transactionManager,
                                       JdbcPagingItemReader<AccountRef> accountReader,
                                       StatementProcessor statementProcessor,
                                       JpaItemWriter<AccountStatement> statementWriter,
                                       StatementSkipListener skipListener,
                                       @Value("${novabank.statement.chunk-size:50}") int chunkSize) {
        return new StepBuilder("generateStatementsStep", jobRepository)
                .<AccountRef, AccountStatement>chunk(chunkSize, transactionManager)
                .reader(accountReader)
                .processor(statementProcessor)
                .writer(statementWriter)
                .faultTolerant()
                .skip(StatementInconsistencyException.class).skipLimit(10)
                .retry(TransientDataAccessException.class).retryLimit(3)
                .listener(skipListener)
                .build();
    }

    @Bean
    public JpaItemWriter<AccountStatement> statementWriter(EntityManagerFactory entityManagerFactory) {
        return new JpaItemWriterBuilder<AccountStatement>()
                .entityManagerFactory(entityManagerFactory)
                .usePersist(true)          // INSERT direct, sans le SELECT préalable d'un merge()
                .build();
    }


    @Bean
    public Step exportStatementsStep(JobRepository jobRepository,
                                     PlatformTransactionManager transactionManager,
                                     JdbcCursorItemReader<StatementRow> exportReader,
                                     FlatFileItemWriter<StatementRow> exportWriter) {
        return new StepBuilder("exportStatementsStep", jobRepository)
                .<StatementRow, StatementRow>chunk(500, transactionManager)
                .reader(exportReader)
                .writer(exportWriter)            // pas de processor : on copie tel quel
                .build();
    }

    @Bean
    @StepScope
    public JdbcCursorItemReader<StatementRow> exportReader(DataSource dataSource,
                                                           @Value("#{jobParameters['period']}") String period) {
        YearMonth ym = YearMonth.parse(period);
        return new JdbcCursorItemReaderBuilder<StatementRow>()
                .name("exportReader")
                .dataSource(dataSource)
                .sql("""
                        SELECT ACCOUNT_NUMBER, CUSTOMER_ID, CURRENCY, OPENING_BALANCE, CLOSING_BALANCE,
                               TOTAL_CREDITS, TOTAL_DEBITS, CREDIT_COUNT, DEBIT_COUNT
                          FROM ACCOUNT_STATEMENT
                         WHERE PERIOD_YEAR = ? AND PERIOD_MONTH = ?
                         ORDER BY ACCOUNT_NUMBER
                        """)
                .queryArguments(List.of(ym.getYear(), ym.getMonthValue()))
                .rowMapper((rs, rowNum) -> new StatementRow(
                        rs.getString("ACCOUNT_NUMBER"), rs.getLong("CUSTOMER_ID"), rs.getString("CURRENCY"),
                        rs.getBigDecimal("OPENING_BALANCE"), rs.getBigDecimal("CLOSING_BALANCE"),
                        rs.getBigDecimal("TOTAL_CREDITS"), rs.getBigDecimal("TOTAL_DEBITS"),
                        rs.getInt("CREDIT_COUNT"), rs.getInt("DEBIT_COUNT")))
                .build();
    }

    @Bean
    @StepScope
    public FlatFileItemWriter<StatementRow> exportWriter(
            @Value("${novabank.statement.export-dir:./exports/statements}") String exportDir,
            @Value("#{jobParameters['period']}") String period) throws IOException {
        Path directory = Path.of(exportDir);
        Files.createDirectories(directory);
        return new FlatFileItemWriterBuilder<StatementRow>()
                .name("exportWriter")
                .resource(new FileSystemResource(directory.resolve("statements-" + period + ".csv")))
                .encoding("UTF-8")
                .shouldDeleteIfExists(true)
                .headerCallback(writer -> writer.write("account_number;customer_id;currency;opening_balance;"
                        + "closing_balance;total_credits;total_debits;credit_count;debit_count"))
                .lineAggregator(StatementBatchConfig::toCsvLine)
                .build();
    }

    private static String toCsvLine(StatementRow r) {
        return String.join(";", r.accountNumber(), String.valueOf(r.customerId()), r.currency(),
                r.openingBalance().toPlainString(), r.closingBalance().toPlainString(),
                r.totalCredits().toPlainString(), r.totalDebits().toPlainString(),
                String.valueOf(r.creditCount()), String.valueOf(r.debitCount()));
    }



}
