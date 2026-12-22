package com.trustMed.claimService.service.impl;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import com.trustMed.claimService.bean.Insurance;
import com.trustMed.claimService.dto.InsuranceClaimDTO;
import com.trustMed.claimService.exception.ConcurrentInsuranceCreationException;
import com.trustMed.claimService.exception.InsuranceConflictException;
import com.trustMed.claimService.repository.InsuranceRepository;
import com.trustMed.claimService.service.InsuranceService;
import com.trustMed.claimService.util.MySqlExceptionUtils;

@Service
public class InsuranceServiceImpl implements InsuranceService{

//	Now We are moving towards constructor injection:
	private final InsuranceRepository insuranceRepository;

	public InsuranceServiceImpl(
			InsuranceRepository insuranceRepository) {
		this.insuranceRepository = insuranceRepository;
	}
//	Benefits include explicit dependencies, easier unit testing, final dependency references and reduced reliance on field injection.

	@Override
	public List<Insurance> getAllInsurance() {
		return insuranceRepository.findAll();
	}

	@Override
	public Insurance createInsurance(Insurance insurance) {
		return insuranceRepository.save(insurance);
	}

	@Override
	public void deleteById(int id) {
		Optional<Insurance> result=insuranceRepository.findById(id);
		if(result.isPresent()) {
			insuranceRepository.deleteById(id);
		}else {
			throw new RuntimeException("Did not found given Insurance id: "+id);
		}
	}

	@Override
	public Insurance findOrCreateInsurance(
			InsuranceClaimDTO dto) {

		return insuranceRepository
				.findByPolicyNumberAndInsuranceCompany(
						dto.getPolicyNumber().trim(),
						dto.getInsuranceCompany().trim()
				)
				.map(existingInsurance -> {

					validateExistingInsurance(
							existingInsurance, dto
					);

					return existingInsurance;
				})
				.orElseGet(() -> createNewInsurance(dto));
	}

	// Validate information against the existing policy
	private void validateExistingInsurance(
			Insurance existingInsurance,
			InsuranceClaimDTO dto) {

		if (!Objects.equals(
				existingInsurance.getInsuredName(),
				dto.getInsuredName().trim())) {

			throw new InsuranceConflictException(
					"Insured name does not match the existing policy."
			);
		}

		if (Double.compare(
				existingInsurance.getPremiumAmount(),
				dto.getPremiumAmount()) != 0) {

			throw new InsuranceConflictException(
					"Premium amount does not match the existing policy."
			);
		}

		if (!Objects.equals(
				existingInsurance.getPolicyDate().toLocalDate(),
				dto.getPolicyDate().toLocalDate())) {

			throw new InsuranceConflictException(
					"Policy date does not match the existing policy."
			);
		}

		// Some legacy policies have NULL insurance type.
		// Do not overwrite existing policy information automatically.
		if (existingInsurance.getInsuranceType() != null
				&& !existingInsurance.getInsuranceType()
				.equalsIgnoreCase(dto.getInsuranceType().trim())) {

			throw new InsuranceConflictException(
					"Insurance type does not match the existing policy."
			);
		}
	}

	// Create insurance only when the policy does not exist
	private Insurance createNewInsurance(
			InsuranceClaimDTO dto) {

		Insurance insurance = new Insurance();

		insurance.setPolicyNumber(
				dto.getPolicyNumber().trim());

		insurance.setInsuranceType(
				dto.getInsuranceType().trim());

		insurance.setInsuredName(
				dto.getInsuredName().trim());

		insurance.setInsuranceCompany(
				dto.getInsuranceCompany().trim());

		insurance.setPremiumAmount(
				dto.getPremiumAmount());

		insurance.setPolicyDate(
				dto.getPolicyDate());

		try {

			return insuranceRepository.saveAndFlush(insurance);

		} catch (DataIntegrityViolationException exception) {

			if (MySqlExceptionUtils.isDuplicateKey(exception)) {

				throw new ConcurrentInsuranceCreationException(
						"Concurrent insurance policy creation detected.",
						exception
				);
			}

			throw exception;
		}

	}
}