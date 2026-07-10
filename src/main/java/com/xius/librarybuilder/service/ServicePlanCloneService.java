package com.xius.librarybuilder.service;
 
import java.util.ArrayList;
import java.util.List;
 
import org.springframework.stereotype.Service;
 
import com.xius.librarybuilder.config.ServicePlanProperties1;
import com.xius.librarybuilder.repository.ServicePlanRepository1;
 
import lombok.RequiredArgsConstructor;
 
@Service
@RequiredArgsConstructor
public class ServicePlanCloneService {
 
	private final ServicePlanRepository1 repository;
 
	private final ServicePlanProperties1 properties;
	
	//CONVERT VOID TO List<Long>
	
	public List<Long> createServicePlansAndMappings(List<String> serviceTypes, Long servicePackageId, Long networkId) {
 
		List<Integer> basicServices = new ArrayList<>();
		
		// ADDE
		List<Long> clonedServicePlanIds = new ArrayList<>();
 
		for (String serviceType : serviceTypes) {
 
			Long sourcePlanId = getDefaultPlan(serviceType);
 
			Long targetPlanId = repository.getNextServicePlanId();
 
			String planName = serviceType.toUpperCase() + "_SP_" + targetPlanId;
 
			repository.cloneServicePlan(sourcePlanId, targetPlanId, planName, networkId);
 
			clonedServicePlanIds.add(targetPlanId);
 
			repository.mapServicePlan(servicePackageId, targetPlanId, networkId);
 
			switch (serviceType.toUpperCase()) {

			case "VOICE" -> basicServices.add(1);

			case "SMS" -> basicServices.add(2);

			case "DATA" -> basicServices.add(3);
			}
		}
 
		repository.createAtpMappings(servicePackageId, networkId, basicServices);
 
		return clonedServicePlanIds;
	}
 
	private Long getDefaultPlan(String serviceType) {
 
		return switch (serviceType.toUpperCase()) {
 
		case "VOICE" -> properties.getVoice();
 
		case "SMS" -> properties.getSms();
 
		case "DATA" -> properties.getData();
 
		default -> throw new RuntimeException("Unsupported service type " + serviceType);
		};
	}
}
 