package com.healthcare.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "lab_tests")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LabTest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @ManyToOne
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    @ManyToOne
    @JoinColumn(name = "lab_staff_id")
    private LabStaff labStaff;

    @Column(name = "test_name", nullable = false)
    private String testName;

    @Column(nullable = false)
    private String status; // PENDING, IN_PROGRESS, COMPLETED

    @Column(name = "request_date", nullable = false)
    private LocalDate requestDate;

    @Column(name = "completed_date")
    private LocalDate completedDate;

    @Column(length = 5000)
    private String results;

    @Column(name = "result_file_path")
    private String resultFilePath;
}
