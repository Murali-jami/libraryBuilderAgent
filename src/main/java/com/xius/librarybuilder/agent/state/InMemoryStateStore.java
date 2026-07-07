package com.xius.librarybuilder.agent.state;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

@Service
public class InMemoryStateStore {

	private final Map<String, AgentState> states = new ConcurrentHashMap<>();

	public void save(AgentState state) {
		states.put(state.getSessionId(), state);
	}

	public AgentState get(String sessionId) {
		return states.get(sessionId);
	}

	public void remove(String sessionId) {
		states.remove(sessionId);
	}
}
