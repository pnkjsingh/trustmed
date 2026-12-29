package com.trustMed.claimService.integration.unit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.scheduling.annotation.ScheduledAnnotationBeanPostProcessor;

import com.trustMed.claimService.scheduler.QuestionnaireOutboxScheduler;
import com.trustMed.claimService.service.impl.QuestionnaireOutboxProcessor;

class QuestionnaireOutboxSchedulerTest {

	private final ApplicationContextRunner contextRunner =
			new ApplicationContextRunner()
				.withUserConfiguration(
						QuestionnaireOutboxScheduler.class)
				.withBean(
						QuestionnaireOutboxProcessor.class,
						() -> mock(
								QuestionnaireOutboxProcessor.class)
						);

	// 1. Respect configured batch size.
	@Test
	void shouldRespectBatchSize() {
		QuestionnaireOutboxProcessor processor =
				mock(QuestionnaireOutboxProcessor.class);
		when(processor.processNextEvent())
			.thenReturn(true);

		QuestionnaireOutboxScheduler scheduler =
				new QuestionnaireOutboxScheduler(processor, 10);

		scheduler.processOutboxEvents();

		verify(processor, times(10))
				.processNextEvent();
	}

	// 2. Stop when no event is available.
	@Test
	void shouldStopWhenQueueIsEmpty() {
		QuestionnaireOutboxProcessor processor =
				mock(QuestionnaireOutboxProcessor.class);

		when(processor.processNextEvent())
			.thenReturn(true, true, false);

		QuestionnaireOutboxScheduler scheduler =
				new QuestionnaireOutboxScheduler(processor, 10);

		scheduler.processOutboxEvents();
		verify(processor, times(3))
				.processNextEvent();
	}

	// 3. Stop cycle safely when an exception occurs.
	@Test
	void shouldStopCycleOnException() {
		QuestionnaireOutboxProcessor processor =
				mock(QuestionnaireOutboxProcessor.class);

		when(processor.processNextEvent())
				.thenThrow(new IllegalStateException(
						"Database unavailable"));

		QuestionnaireOutboxScheduler scheduler =
				new QuestionnaireOutboxScheduler(processor, 10);

		assertDoesNotThrow(
				scheduler::processOutboxEvents);

		verify(processor, times(1))
				.processNextEvent();
	}

	// 4. Scheduler disabled by default.
	@Test
	void shouldBeDisabledWhenPropertyIsMissing() {

		contextRunner.run(context -> {
			assertNull(context.getStartupFailure());
			assertTrue(context.getBeansOfType(
					QuestionnaireOutboxScheduler.class)
					.isEmpty());
		});
	}

	// 5. Scheduler explicitly disabled.
	@Test
	void shouldBeDisabledWhenPropertyIsFalse() {
		contextRunner
				.withPropertyValues(
						"trustmed.outbox.enabled=false")
				.run(context -> {
					assertNull(context.getStartupFailure());
					assertTrue(context.getBeansOfType(
							QuestionnaireOutboxScheduler.class)
							.isEmpty());
				});
	}

	// 6. Scheduler explicitly enabled.
	@Test
	void shouldBeEnabledWhenPropertyIsTrue() {
		contextRunner
				.withPropertyValues(
						"trustmed.outbox.enabled=true",
						"trustmed.outbox.poll-delay-ms=60000",
						"trustmed.outbox.batch-size=10")
				.run(context -> {
					assertNull(context.getStartupFailure());
					assertEquals(1,
							context.getBeansOfType(
									QuestionnaireOutboxScheduler.class)
									.size());

					ScheduledAnnotationBeanPostProcessor postProcessor =
							context.getBean(
									ScheduledAnnotationBeanPostProcessor.class);

					assertFalse(
							postProcessor
								.getScheduledTasks()
								.isEmpty());
					}
				);
	}
}
