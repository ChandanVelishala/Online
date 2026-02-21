package com.healthcare.service;

import com.healthcare.dto.LabTestRequest;
import com.healthcare.model.Doctor;
import com.healthcare.model.LabStaff;
import com.healthcare.model.LabTest;
import com.healthcare.model.Patient;
import com.healthcare.repository.DoctorRepository;
import com.healthcare.repository.LabStaffRepository;
import com.healthcare.repository.LabTestRepository;
import com.healthcare.repository.PatientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@Service
public class LabService {

    @Autowired
    private LabTestRepository labTestRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private LabStaffRepository labStaffRepository;

    @Value("${app.results.storage.path}")
    private String resultsStoragePath;

    public List<LabTest> getAllLabTests() {
        return labTestRepository.findAll();
    }

    public List<LabTest> getPendingLabTests() {
        return labTestRepository.findByStatus("PENDING");
    }

    public List<LabTest> getLabTestsByPatient(Long patientId) {
        return labTestRepository.findByPatientId(patientId);
    }

    public List<LabTest> getLabTestsByDoctor(Long doctorId) {
        return labTestRepository.findByDoctorId(doctorId);
    }

    public LabTest getLabTestById(Long id) {
        return labTestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lab test not found"));
    }

    @Transactional
    public LabTest requestLabTest(Long doctorId, LabTestRequest request) {
        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new RuntimeException("Patient not found"));

        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        LabTest labTest = new LabTest();
        labTest.setPatient(patient);
        labTest.setDoctor(doctor);
        labTest.setTestName(request.getTestName());
        labTest.setStatus("PENDING");
        labTest.setRequestDate(LocalDate.now());

        return labTestRepository.save(labTest);
    }

    @Transactional
    public LabTest uploadResults(Long labTestId, Long labStaffId, String results, MultipartFile file) throws IOException {
        LabTest labTest = labTestRepository.findById(labTestId)
                .orElseThrow(() -> new RuntimeException("Lab test not found"));

        LabStaff labStaff = labStaffRepository.findById(labStaffId)
                .orElseThrow(() -> new RuntimeException("Lab staff not found"));

        labTest.setLabStaff(labStaff);
        labTest.setResults(results);
        labTest.setStatus("COMPLETED");
        labTest.setCompletedDate(LocalDate.now());

        // Save file if provided
        if (file != null && !file.isEmpty()) {
            File directory = new File(resultsStoragePath);
            if (!directory.exists()) {
                directory.mkdirs();
            }

            String filename = "result_" + labTestId + "_" + file.getOriginalFilename();
            String filepath = resultsStoragePath + File.separator + filename;
            file.transferTo(new File(filepath));
            labTest.setResultFilePath(filepath);
        }

        return labTestRepository.save(labTest);
    }

    @Transactional
    public LabTest updateLabTestStatus(Long labTestId, String status) {
        LabTest labTest = labTestRepository.findById(labTestId)
                .orElseThrow(() -> new RuntimeException("Lab test not found"));

        labTest.setStatus(status);
        return labTestRepository.save(labTest);
    }
}
