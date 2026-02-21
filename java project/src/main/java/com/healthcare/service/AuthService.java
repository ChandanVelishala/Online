package com.healthcare.service;

import com.healthcare.dto.AuthResponse;
import com.healthcare.dto.PatientSignupRequest;
import com.healthcare.dto.StaffSignupRequest;
import com.healthcare.model.*;
import com.healthcare.repository.*;
import com.healthcare.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private LabStaffRepository labStaffRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Transactional
    public AuthResponse registerStaff(StaffSignupRequest request) {
        // Check if username already exists
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already exists");
        }

        // Create user
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEmail(request.getEmail());
        user.setRole(request.getRole());
        user.setUserType("STAFF");
        user = userRepository.save(user);

        Long entityId = null;
        String name = request.getName();

        // Create role-specific entity
        switch (request.getRole()) {
            case "ADMIN":
                Admin admin = new Admin();
                admin.setUser(user);
                admin.setName(request.getName());
                admin.setPhone(request.getPhone());
                admin = adminRepository.save(admin);
                entityId = admin.getId();
                break;

            case "DOCTOR":
                Doctor doctor = new Doctor();
                doctor.setUser(user);
                doctor.setName(request.getName());
                doctor.setPhone(request.getPhone());
                doctor.setSpecialization(request.getSpecialization());
                doctor = doctorRepository.save(doctor);
                entityId = doctor.getId();
                break;

            case "LAB_STAFF":
                LabStaff labStaff = new LabStaff();
                labStaff.setUser(user);
                labStaff.setName(request.getName());
                labStaff.setPhone(request.getPhone());
                labStaff = labStaffRepository.save(labStaff);
                entityId = labStaff.getId();
                break;

            default:
                throw new RuntimeException("Invalid role");
        }

        String token = jwtUtil.generateToken(user.getUsername(), user.getRole(), entityId);
        return new AuthResponse(token, user.getRole(), entityId, name, false);
    }

    @Transactional
    public AuthResponse registerPatient(PatientSignupRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already exists");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        // Create user
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEmail(request.getEmail());
        user.setRole("PATIENT");
        user.setUserType("PATIENT");
        user = userRepository.save(user);

        // Create patient
        Patient patient = new Patient();
        patient.setUser(user);
        patient.setName(request.getName());
        patient.setAge(request.getAge());
        patient.setGender(request.getGender());
        patient.setPhone(request.getPhone());
        patient.setAddress(request.getAddress());
        patient = patientRepository.save(patient);

        String token = jwtUtil.generateToken(user.getUsername(), "PATIENT", patient.getId());
        return new AuthResponse(token, "PATIENT", patient.getId(), patient.getName(), false);
    }

    public AuthResponse loginStaff(String username, String password) {
        User user = userRepository.findByUsernameAndUserType(username, "STAFF")
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }

        Long entityId = null;
        String name = "";

        switch (user.getRole()) {
            case "ADMIN":
                Admin admin = adminRepository.findByUserId(user.getId())
                        .orElseThrow(() -> new RuntimeException("Admin not found"));
                entityId = admin.getId();
                name = admin.getName();
                break;

            case "DOCTOR":
                Doctor doctor = doctorRepository.findByUserId(user.getId())
                        .orElseThrow(() -> new RuntimeException("Doctor not found"));
                entityId = doctor.getId();
                name = doctor.getName();
                break;

            case "LAB_STAFF":
                LabStaff labStaff = labStaffRepository.findByUserId(user.getId())
                        .orElseThrow(() -> new RuntimeException("Lab staff not found"));
                entityId = labStaff.getId();
                name = labStaff.getName();
                break;
        }

        String token = jwtUtil.generateToken(username, user.getRole(), entityId);
        boolean changeRequired = user.isRequiresPasswordChange();
        return new AuthResponse(token, user.getRole(), entityId, name, changeRequired);
    }

    public AuthResponse loginPatient(String username, String password) {
        User user = userRepository.findByUsernameAndUserType(username, "PATIENT")
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }

        Patient patient = patientRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Patient not found"));

        String token = jwtUtil.generateToken(username, "PATIENT", patient.getId());
        return new AuthResponse(token, "PATIENT", patient.getId(), patient.getName(), false);
    }
}
