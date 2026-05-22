package com.datasentry.application.batch;

import com.datasentry.domain.model.RuleType;
import com.datasentry.domain.model.Violation;
import com.datasentry.infrastructure.persistence.ValidationRun;
import com.datasentry.infrastructure.persistence.ValidationRunRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.*;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.database.JdbcBatchItemWriter;
import org.springframework.batch.item.database.JdbcPagingItemReader;
import org.springframework.batch.item.database.Order;
import org.springframework.batch.item.database.PagingQueryProvider;
import org.springframework.batch.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.batch.item.database.builder.JdbcPagingItemReaderBuilder;
import org.springframework.batch.item.database.support.SqlPagingQueryProviderFactoryBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Configuration
public class ValidationBatchConfig {

    private static final Logger log = LoggerFactory.getLogger(ValidationBatchConfig.class);

    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;
    private final DataSource dataSource;
    private final ValidationRunRepository validationRunRepository;

    public ValidationBatchConfig(JobRepository jobRepository, PlatformTransactionManager transactionManager,
                                 DataSource dataSource, ValidationRunRepository validationRunRepository) {
        this.jobRepository = jobRepository;
        this.transactionManager = transactionManager;
        this.dataSource = dataSource;
        this.validationRunRepository = validationRunRepository;
    }

    @Bean
    public Job validationJob(Step validationStep, Step cleanupStep) {
        return new JobBuilder("datasentry-validation-job", jobRepository)
                .start(validationStep)
                .next(cleanupStep)
                .build();
    }

    @Bean
    public Step validationStep(JdbcPagingItemReader<Map<String, Object>> reader,
                               ItemProcessor<Map<String, Object>, Violation> processor,
                               JdbcBatchItemWriter<Violation> writer,
                               StepExecutionListener validationStepListener) {
        return new StepBuilder("validation-step", jobRepository)
                .<Map<String, Object>, Violation>chunk(1000, transactionManager)
                .reader(reader)
                .processor(processor)
                .writer(writer)
                .listener(validationStepListener)
                .build();
    }

    @Bean
    @StepScope
    public JdbcPagingItemReader<Map<String, Object>> validationReader(
            @Value("#{jobParameters['table']}") String table,
            @Value("#{jobParameters['column']}") String column) throws Exception {

        SqlPagingQueryProviderFactoryBean provider = new SqlPagingQueryProviderFactoryBean();
        provider.setDataSource(dataSource);
        provider.setSelectClause("select id, " + column);
        provider.setFromClause("from " + table);
        provider.setSortKey("id");

        return new JdbcPagingItemReaderBuilder<Map<String, Object>>()
                .name("validationReader")
                .dataSource(dataSource)
                .queryProvider(provider.getObject())
                .pageSize(1000)
                .rowMapper((rs, rowNum) -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", rs.getObject("id"));
                    map.put(column, rs.getObject(column));
                    return map;
                })
                .build();
    }

    @Bean
    @StepScope
    public ItemProcessor<Map<String, Object>, Violation> validationProcessor(
            @Value("#{jobParameters['table']}") String table,
            @Value("#{jobParameters['column']}") String column,
            @Value("#{jobParameters['ruleType']}") String ruleTypeStr,
            @Value("#{jobParameters['min']}") Double min,
            @Value("#{jobParameters['max']}") Double max) {

        return item -> {
            RuleType ruleType = RuleType.valueOf(ruleTypeStr);
            Object valueObj = item.get(column);
            boolean isViolating = false;

            if (ruleType == RuleType.NULLABILITY) {
                if (valueObj == null) {
                    isViolating = true;
                }
            } else if (ruleType == RuleType.RANGE) {
                if (valueObj != null) {
                    try {
                        double val = Double.parseDouble(valueObj.toString());
                        if (min != null && val < min) isViolating = true;
                        if (max != null && val > max) isViolating = true;
                    } catch (NumberFormatException ignored) {}
                }
            }

            if (isViolating) {
                String pkValue = item.get("id") != null ? item.get("id").toString() : "UNKNOWN";
                String violatedValue = valueObj != null ? valueObj.toString() : "NULL";
                return new Violation(table, column, pkValue, violatedValue, ruleType, Instant.now());
            }
            return null;
        };
    }

    @Bean
    @StepScope
    public JdbcBatchItemWriter<Violation> validationWriter(
            @Value("#{jobParameters['runId']}") Long runId) {
        return new JdbcBatchItemWriterBuilder<Violation>()
                .dataSource(dataSource)
                .sql("INSERT INTO validation_violations (run_id, primary_key_value, violated_value, detected_at) " +
                        "VALUES (:runId, :primaryKeyValue, :violatedValue, :detectedAt)")
                .itemPreparedStatementSetter((violation, ps) -> {
                    ps.setLong(1, runId);
                    ps.setString(2, violation.primaryKeyValue());
                    ps.setString(3, violation.violatedValue());
                    ps.setObject(4, java.sql.Timestamp.from(violation.detectedAt()));
                })
                .build();
    }

    @Bean
    @StepScope
    public StepExecutionListener validationStepListener(
            @Value("#{jobParameters['runId']}") Long runId) {
        return new StepExecutionListener() {
            @Override
            public ExitStatus afterStep(StepExecution stepExecution) {
                ValidationRun run = validationRunRepository.findById(runId).orElse(null);
                if (run != null) {
                    run.setFinishedAt(Instant.now());
                    run.setTotalChecked((long) stepExecution.getReadCount());
                    run.setTotalViolations((long) stepExecution.getWriteCount());
                    if (stepExecution.getStatus() == BatchStatus.COMPLETED) {
                        run.setStatus("SUCCESS");
                    } else {
                        run.setStatus("FAILED");
                    }
                    validationRunRepository.save(run);
                }
                return stepExecution.getExitStatus();
            }
        };
    }

    @Bean
    public Step cleanupStep(JdbcTemplate jdbcTemplate, @Value("${datasentry.retention.days:90}") int retentionDays) {
        return new StepBuilder("cleanup-step", jobRepository)
                .tasklet((contribution, chunkContext) -> {
                    log.info("Running cleanup task for records older than {} days", retentionDays);
                    String sql = "DELETE FROM validation_runs WHERE started_at < NOW() - INTERVAL '" + retentionDays + " days'";
                    int deleted = jdbcTemplate.update(sql);
                    log.info("Deleted {} old validation runs", deleted);
                    return org.springframework.batch.repeat.RepeatStatus.FINISHED;
                }, transactionManager)
                .build();
    }
}
