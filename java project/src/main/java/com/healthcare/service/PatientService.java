package com.healthcare.service;

import com.healthcare.model.Medication;
import com.healthcare.model.Patient;
import com.healthcare.model.Prescription;
import com.healthcare.repository.PatientRepository;
import com.healthcare.repository.PrescriptionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PatientService {

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private PrescriptionRepository prescriptionRepository;

    public Patient getPatientById(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient not found"));
    }

    public List<Medication> getAllMedicationsByPatient(Long patientId) {
        List<Prescription> prescriptions = prescriptionRepository.findByPatientId(patientId);
        List<Medication> allMedications = new ArrayList<>();
        
        for (Prescription prescription : prescriptions) {
            allMedications.addAll(prescription.getMedications());
        }
        
        return allMedications;
    }
}
