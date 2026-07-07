package com.xius.librarybuilder.agent.service;

import org.springframework.stereotype.Service;

import com.xius.librarybuilder.agent.state.AgentState;

@Service
public class InterruptService {

	public AgentState interrupt(AgentState state, String reason) {

		state.setInterrupted(true);
		state.setInterruptReason(reason);

		return state;
	}
}