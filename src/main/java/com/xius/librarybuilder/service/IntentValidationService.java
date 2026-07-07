//package com.xius.librarybuilder.service;
//
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Map;
//
//import org.springframework.stereotype.Service;
//
//import com.xius.librarybuilder.model.ParsedIntent;
//import com.xius.librarybuilder.model.ValidationResult;
//
//import lombok.extern.slf4j.Slf4j;
//
//@Service
//@Slf4j
//public class IntentValidationService {
//
//    private static final Map<String, List<String>> REQUIRED_FIELDS =
//            Map.of(
//                    "ATP",
//                    List.of("charge", "validity", "benefits"),
//
//                    "TARIFF_PACKAGE",
//                    List.of("benefits"),
//                    "TP",
//                    List.of("serviceTypes")
//            );
//
//    public ValidationResult validate(ParsedIntent intent) {
//
//        if (intent == null) {
//
//            return ValidationResult.failure(
//                    List.of("Unable to parse request"));
//        }
//
//        if (intent.getObjectType() == null
//                || intent.getObjectType().isBlank()) {
//
//            return ValidationResult.failure(
//                    List.of("objectType"));
//        }
//
//        List<String> requiredFields =
//                REQUIRED_FIELDS.get(
//                        intent.getObjectType());
//
//        if (requiredFields == null) {
//
//            return ValidationResult.failure(
//                    List.of("Unsupported objectType"));
//        }
//
//        List<String> missingFields =
//                new ArrayList<>();
//
//        for (String field : requiredFields) {
//
//            switch (field) {
//
//                case "charge":
//                    if (intent.getCharge() == null) {
//                        missingFields.add(field);
//                    }
//                    break;
//
//                case "validity":
//                    if (intent.getValidity() == null) {
//                        missingFields.add(field);
//                    }
//                    break;
//
//                case "benefits":
//                    if (intent.getBenefits() == null
//                            || intent.getBenefits().isEmpty()) {
//
//                        missingFields.add(field);
//                    }
//                    break;
//            }
//        }
//
//        if (!missingFields.isEmpty()) {
//
//            return ValidationResult.failure(
//                    missingFields);
//        }
//
//        return ValidationResult.success();
//    }
//}

package com.xius.librarybuilder.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.xius.librarybuilder.model.ParsedIntent;
import com.xius.librarybuilder.model.ValidationResult;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class IntentValidationService {

	private static final Map<String, List<String>> REQUIRED_FIELDS = Map.of("ATP",
			List.of("benefits", "charge", "validity"),

			"TP", List.of("serviceTypes"),

			"TARIFF_PACKAGE", List.of("benefits", "charge", "validity", "serviceTypes"));

	public ValidationResult validate(ParsedIntent intent) {

		if (intent == null) {

			return ValidationResult.failure(List.of("Unable to parse request"));
		}

		if (intent.getObjectType() == null || intent.getObjectType().isBlank()) {

			return ValidationResult.failure(List.of("objectType"));
		}

		List<String> requiredFields = REQUIRED_FIELDS.get(intent.getObjectType());

		if (requiredFields == null) {

			return ValidationResult.failure(List.of("Unsupported objectType"));
		}

		List<String> missingFields = new ArrayList<>();

		for (String field : requiredFields) {

			switch (field) {

			case "charge":
				if (intent.getCharge() == null) {
					missingFields.add(field);
				}
				break;

			case "validity":
				if (intent.getValidity() == null) {
					missingFields.add(field);
				}
				break;

			case "benefits":
				if (intent.getBenefits() == null || intent.getBenefits().isEmpty()) {

					missingFields.add(field);
				}
				break;

			case "serviceTypes":
				if (intent.getServiceTypes() == null || intent.getServiceTypes().isEmpty()) {

					missingFields.add(field);
				}
				break;
			}
		}

		if (!missingFields.isEmpty()) {

			return ValidationResult.failure(missingFields);
		}

		return ValidationResult.success();
	}
}
