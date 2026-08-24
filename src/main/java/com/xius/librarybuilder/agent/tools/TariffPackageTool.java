package com.xius.librarybuilder.agent.tools;

import org.springframework.stereotype.Component;

import com.xius.librarybuilder.model.AgentContext;
import com.xius.librarybuilder.service.TariffPackageOrchestrator;
import com.xius.librarybuilder.service.TariffPackageService.TariffPackageResult;

@Component
public class TariffPackageTool implements WorkflowTool {

    private final TariffPackageOrchestrator tariffOrchestrator;

    TariffPackageTool(TariffPackageOrchestrator tariffOrchestrator) {
        this.tariffOrchestrator = tariffOrchestrator;
    }

    @Override
    public AgentContext execute(AgentContext context) {

        TariffPackageResult result =
                tariffOrchestrator.execute(context.getIntent());

        context.put("tariffPackageResult", result);

        return context;
    }
}