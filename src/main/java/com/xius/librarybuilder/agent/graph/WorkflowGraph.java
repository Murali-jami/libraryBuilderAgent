package com.xius.librarybuilder.agent.graph;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.xius.librarybuilder.agent.execution.WorkflowCancellationRegistry;
import com.xius.librarybuilder.agent.node.ApprovalNode;
import com.xius.librarybuilder.agent.node.InterruptNode;
import com.xius.librarybuilder.agent.node.ParseNode;
import com.xius.librarybuilder.agent.node.ToolNode;
import com.xius.librarybuilder.agent.node.ValidationNode;
import com.xius.librarybuilder.agent.state.AgentState;
import com.xius.librarybuilder.exception.WorkflowCancelledException;

@Service
public class WorkflowGraph {

    private static final Logger log = LoggerFactory.getLogger(WorkflowGraph.class);

    @Autowired
    private ParseNode parseNode;

    @Autowired
    private ValidationNode validationNode;

    @Autowired
    private InterruptNode interruptNode;

    @Autowired
    private ApprovalNode approvalNode;

    @Autowired
    private ToolNode toolNode;

    @Autowired
    private WorkflowCancellationRegistry cancellationRegistry;

    public Object run(AgentState state) {

        long workflowStart = System.currentTimeMillis();

        try {

            long parseStart = System.currentTimeMillis();

            state = parseNode.execute(state);

            log.info("ParseNode completed in {} ms",
                    System.currentTimeMillis() - parseStart);

            checkCancelled(state);

            Object result = advance(state);

            log.info("Total Workflow completed in {} ms",
                    System.currentTimeMillis() - workflowStart);

            return result;

        } catch (Exception e) {

            log.error("Workflow failed after {} ms",
                    System.currentTimeMillis() - workflowStart, e);

            throw e;
        }
    }

    /**
     * Continues an in-flight session without re-parsing the original prompt.
     */
    public Object advance(AgentState state) {

        long advanceStart = System.currentTimeMillis();

        checkCancelled(state);

        long validationStart = System.currentTimeMillis();

        state = validationNode.execute(state);

        log.info("ValidationNode completed in {} ms",
                System.currentTimeMillis() - validationStart);

        checkCancelled(state);

        if (!state.getValidationResult().isValid()) {

            long interruptStart = System.currentTimeMillis();

            Object response = interruptNode.execute(state);

            log.info("InterruptNode completed in {} ms",
                    System.currentTimeMillis() - interruptStart);

            log.info("Advance completed in {} ms",
                    System.currentTimeMillis() - advanceStart);

            return response;
        }

        if (!state.isApproved()) {

            long approvalStart = System.currentTimeMillis();

            Object response = approvalNode.execute(state);

            log.info("ApprovalNode completed in {} ms",
                    System.currentTimeMillis() - approvalStart);

            log.info("Advance completed in {} ms",
                    System.currentTimeMillis() - advanceStart);

            return response;
        }

        checkCancelled(state);

        long toolStart = System.currentTimeMillis();

        Object response = toolNode.execute(state);

        log.info("ToolNode completed in {} ms",
                System.currentTimeMillis() - toolStart);

        log.info("Advance completed in {} ms",
                System.currentTimeMillis() - advanceStart);

        return response;
    }

    private void checkCancelled(AgentState state) {

        if (cancellationRegistry.isCancelled(state.getRequestId())) {

            throw new WorkflowCancelledException(state.getRequestId());
        }
    }
}