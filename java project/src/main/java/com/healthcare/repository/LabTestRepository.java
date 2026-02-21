package com.healthcare.repository;

import com.healthcare.model.LabTest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LabTestRepository extends JpaRepository<LabTest, Long> {
    
    List<LabTest> findByPatientId(Long patientId);
    
    List<LabTest> findByDoctorId(Long doctorId);
    
    List<LabTest> findByStatus(String status);
    
    List<LabTest> findByLabStaffId(Long labStaffId);
}
