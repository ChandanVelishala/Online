package com.healthcare.service;

import com.healthcare.dto.PrescriptionRequest;
import com.healthcare.model.Doctor;
import com.healthcare.model.Medication;
import com.healthcare.model.Patient;
import com.healthcare.model.Prescription;
import com.healthcare.repository.DoctorRepository;
import com.healthcare.repository.MedicationRepository;
import com.healthcare.repository.PatientRepository;
import com.healthcare.repository.PrescriptionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class PrescriptionService {

    @Autowired
    private PrescriptionRepository prescriptionRepository;

    @Autowired
    private MedicationRepository medicationRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    public List<Prescription> getPrescriptionsByPatient(Long patientId) {
        return prescriptionRepository.findByPatientId(patientId);
    }

    public List<Prescription> getPrescriptionsByDoctor(Long doctorId) {
        return prescriptionRepository.findByDoctorId(doctorId);
    }

    @Transactional
    public Prescription createPrescription(Long doctorId, PrescriptionRequest request) {
        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new RuntimeException("Patient not found"));

        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        Prescription prescription = new Prescription();
        prescription.setPatient(patient);
        prescription.setDoctor(doctor);
        prescription.setNotes(request.getNotes());
        prescription.setPrescriptionDate(LocalDate.now());
        prescription = prescriptionRepository.save(prescription);

        // Add medications
        for (PrescriptionRequest.MedicationDTO medDto : request.getMedications()) {
            Medication medication = new Medication();
            medication.setPrescription(prescription);
            medication.setName(medDto.getName());
            medication.setDosage(medDto.getDosage());
            medication.setFrequency(medDto.getFrequency());
            medication.setDuration(medDto.getDuration());
            medicationRepository.save(medication);
        }

        return prescription;
    }

    public List<Medication> getMedicationsByPrescription(Long prescriptionId) {
        return medicationRepository.findByPrescriptionId(prescriptionId);
    }
}
