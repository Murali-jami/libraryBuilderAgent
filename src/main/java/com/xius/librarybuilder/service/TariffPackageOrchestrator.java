package com.xius.librarybuilder.service;

import org.springframework.stereotype.Service;

import com.xius.librarybuilder.model.ParsedIntent;
import com.xius.librarybuilder.service.AtpOrchestratorService.AtpResult;
import com.xius.librarybuilder.service.TariffPackageService.TariffPackageResult;

@Service
public class TariffPackageOrchestrator {
    

    private final AtpOrchestratorService atpService;
    private final TariffPlanService tpService;
    private final PeriodicChargeService chargeService;
    private final TariffPackageService tariffPackageService;


    public TariffPackageOrchestrator(
            AtpOrchestratorService atpService,
            TariffPlanService tpService,
            PeriodicChargeService chargeService,
            TariffPackageService tariffPackageService) {
        this.atpService = atpService;
        this.tpService = tpService;
        this.chargeService = chargeService;
        this.tariffPackageService = tariffPackageService;
    }
    public TariffPackageResult execute(ParsedIntent intent) {
        
        // ATP
        AtpResult atpResult = atpService.createOrResolveAtp(intent);

        // TP
        Long servicePackageId = tpService.createTariffPlan(intent);

    //     // Charge
    //     String chargeId = chargeService.resolveOrCreatePeriodicCharge(intent);

    //     // Tariff Package
    //     return tariffPackageService.createOrResolveTariffPackage(
    //             intent,
    //             atpResult,
    //             servicePackageId,
    //             chargeId);
    return tariffPackageService.createOrResolveTariffPackage(intent);
    }
}
