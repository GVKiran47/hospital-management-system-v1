package com.project.hospitalmanagementsystem.service;

import com.project.hospitalmanagementsystem.entity.Insurance;
import com.project.hospitalmanagementsystem.entity.Patient;
import com.project.hospitalmanagementsystem.repository.PatientRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class InsuranceService {

    private final PatientRepository patientRepository;

    public Patient assignInsuranceToPatient(Insurance insurance, Long patientId) {
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new EntityNotFoundException("Patient not found with id: " + patientId));
        patient.setInsurance(insurance);
        insurance.setPatient(patient); // bidirectional consistency maintenance
        return patient;
    }
}
