package com.healthcare.repository;

import com.healthcare.model.LabStaff;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LabStaffRepository extends JpaRepository<LabStaff, Long> {
    
    Optional<LabStaff> findByUserId(Long userId);
}
