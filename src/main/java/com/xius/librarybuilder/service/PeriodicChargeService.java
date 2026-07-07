package com.xius.librarybuilder.service;

import java.math.BigDecimal;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.xius.librarybuilder.config.BundleProperties;
import com.xius.librarybuilder.repository.PeriodicChargeRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PeriodicChargeService {

	private final PeriodicChargeRepository periodicChargeRepository;
	private final BundleProperties bundleProperties;

	/**
	 * Resolves or creates a periodic (recurring) charge. {@code ownerId} is only
	 * used for logging/traceability — it can be a bundleId (ATP workflow) or a
	 * tariffPackageId (Tariff Plan workflow).
	 */
	public Optional<String> resolveOrCreatePeriodicCharge(Long ownerId, Long networkId, BigDecimal charge) {

		if (charge == null || charge.compareTo(BigDecimal.ZERO) <= 0) {
			return Optional.empty();
		}

		String chargeId = periodicChargeRepository.createPeriodicCharge(networkId, charge,
				bundleProperties.getValidityDays(), bundleProperties.getCreatedBy());

		log.info("Periodic charge resolved. ownerId={}, chargeId={}", ownerId, chargeId);

		return Optional.of(chargeId);
	}
}