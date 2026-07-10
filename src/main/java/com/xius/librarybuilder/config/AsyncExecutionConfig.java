package com.xius.librarybuilder.config;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Dedicated thread pool for the one truly long-running, cancellable step in
 * the workflow: the blocking LLM call in AiTariffParserService. Running it
 * on its own executor (instead of directly on the servlet request thread)
 * gives us a real Future we can call cancel(true) on from the /cancel
 * endpoint, which interrupts the thread that's blocked waiting on the model
 * response - the closest thing to a "hard stop" this synchronous pipeline
 * can offer.
 *
 * Java 17 here, so a plain cached pool rather than virtual threads (which
 * would be the natural upgrade on Java 21+).
 */
@Configuration
public class AsyncExecutionConfig {

	@Bean
	public ExecutorService workflowExecutor() {

		return Executors.newCachedThreadPool();
	}
}
