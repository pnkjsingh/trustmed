package com.trustMed.claimService.scheduler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import com.trustMed.claimService.service.impl.QuestionnaireOutboxProcessor;

@Configuration(proxyBeanMethods = false)
@EnableScheduling
@ConditionalOnProperty(
        prefix = "trustmed.outbox",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = false
)
public class QuestionnaireOutboxScheduler {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(
                    QuestionnaireOutboxScheduler.class);

    private final QuestionnaireOutboxProcessor processor;

    private final int batchSize;


    public QuestionnaireOutboxScheduler(
            QuestionnaireOutboxProcessor processor,
            @Value("${trustmed.outbox.batch-size:10}")
            int batchSize) {

        if (batchSize <= 0) {

            throw new IllegalArgumentException(
                    "Outbox batch size must be greater than zero");
        }

        this.processor = processor;
        this.batchSize = batchSize;
    }


    @Scheduled(
            fixedDelayString =
                    "${trustmed.outbox.poll-delay-ms:5000}"
    )
    public void processOutboxEvents() {

        try {

            for (int i = 0; i < batchSize; i++) {

                boolean processed =
                        processor.processNextEvent();

                if (!processed) {

                    break;
                }
            }

        } catch (RuntimeException exception) {

            LOGGER.error(
                    "Outbox processing cycle failed. Error type: {}",
                    exception.getClass().getSimpleName());
        }
    }
}