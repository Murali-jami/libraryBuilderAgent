package com.xius.librarybuilder.agent.execution;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Central place that answers two questions for any in-flight workflow request:
 *   1. "has someone asked for requestId to stop?" (isCancelled)
 *   2. "if so, is there an actual interruptible task backing it right now?" (activeTasks)
 *
 * A request is registered the moment it enters AgentWorkflowService and
 * unregistered in a finally block once it settles (success, failure, or
 * cancellation) - so a stray /cancel call for an id that's already finished
 * or was never started is just a no-op (cancel() returns false).
 *
 * This is intentionally plain in-memory state (like InMemoryStateStore) -
 * if you move to multiple backend instances behind a load balancer, this
 * needs to move to something shared (Redis, etc.) since a /cancel call
 * could land on a different instance than the one running the request.
 */
@Component
public class WorkflowCancellationRegistry {

	private static final Logger log = LoggerFactory.getLogger(WorkflowCancellationRegistry.class);

	private final Map<String, AtomicBoolean> cancelledFlags = new ConcurrentHashMap<>();

	private final Map<String, Future<?>> activeTasks = new ConcurrentHashMap<>();

	/** Call once, right when a request starts being processed. */
	public void register(String requestId) {

		if (requestId == null) {
			log.warn("register() called with null requestId - this request will be UNCANCELLABLE "
					+ "(the frontend never sent a requestId, or it wasn't wired through the DTO)");
			return;
		}

		cancelledFlags.put(requestId, new AtomicBoolean(false));

		log.debug("Registered requestId={} for cancellation tracking", requestId);
	}

	/**
	 * Attach the interruptible unit of work currently running for this
	 * request (e.g. the Future wrapping the blocking LLM call) so that
	 * cancel() can call Future#cancel(true) and actually interrupt it,
	 * instead of only being noticed at the next cooperative checkpoint.
	 *
	 * If a cancel() call already came in for this requestId BEFORE the task
	 * existed (race between register() and the LLM call actually starting),
	 * we cancel it immediately here instead of losing the request - this is
	 * the fix for the "ran to completion anyway" bug.
	 */
	public void registerTask(String requestId, Future<?> future) {

		if (requestId == null) return;

		activeTasks.put(requestId, future);

		if (isCancelled(requestId)) {
			log.info("requestId={} was already marked cancelled before its task was registered - "
					+ "cancelling immediately", requestId);
			future.cancel(true);
		}
	}

	/** Detach the task once it completes on its own (success or failure). */
	public void unregisterTask(String requestId) {

		if (requestId == null) return;

		activeTasks.remove(requestId);
	}

	/** Cooperative checkpoint - call between graph nodes. */
	public boolean isCancelled(String requestId) {

		if (requestId == null) return false;

		AtomicBoolean flag = cancelledFlags.get(requestId);

		return flag != null && flag.get();
	}

	/**
	 * Invoked from the /api/workflow/cancel/{requestId} endpoint.
	 *
	 * @return true if a request with this id was found and marked cancelled,
	 *         false if it's unknown (already finished, or never existed - the
	 *         #1 symptom of the frontend and backend disagreeing on the id).
	 */
	public boolean cancel(String requestId) {

		if (requestId == null) return false;

		AtomicBoolean flag = cancelledFlags.get(requestId);

		if (flag == null) {
			log.warn("cancel() called for unknown requestId={} - either it already finished, or the "
					+ "frontend's requestId doesn't match what the backend registered for this request "
					+ "(check that WorkflowRequest/ResumeRequest/ApprovalRequest.requestId is actually "
					+ "populated in the incoming JSON body)", requestId);
			return false;
		}

		flag.set(true);

		Future<?> task = activeTasks.get(requestId);

		if (task != null) {
			log.info("cancel() interrupting active task for requestId={}", requestId);
			// interrupts the thread actually blocked on the LLM/HTTP call
			task.cancel(true);
		} else {
			log.info("cancel() flagged requestId={} but no task was registered yet - "
					+ "registerTask() will cancel it the instant it starts", requestId);
		}

		return true;
	}

	/** Call in a finally block once a request fully settles. */
	public void unregister(String requestId) {

		if (requestId == null) return;

		cancelledFlags.remove(requestId);
		activeTasks.remove(requestId);
	}
}
