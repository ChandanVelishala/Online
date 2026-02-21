package com.healthcare.service;

import com.healthcare.dto.StaffSignupRequest;
import com.healthcare.model.Doctor;
import com.healthcare.model.User;
import com.healthcare.repository.DoctorRepository;
import com.healthcare.repository.UserRepository;
import com.healthcare.model.OnboardingToken;
import com.healthcare.repository.OnboardingTokenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.time.LocalDateTime;

@Service
public class AdminService {

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private OnboardingTokenRepository onboardingTokenRepository;
    
    @Autowired
    private EmailService emailService;

    public List<Doctor> getAllDoctors() {
        return doctorRepository.findAll();
    }

    @Transactional
    public Doctor addDoctor(StaffSignupRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already exists");
        }

        String tempPassword = generateStrongPassword();

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(tempPassword));
        user.setEmail(request.getEmail());
        user.setRole("DOCTOR");
        user.setUserType("STAFF");
        user.setRequiresPasswordChange(true);
        user = userRepository.save(user);

        Doctor doctor = new Doctor();
        doctor.setUser(user);
        doctor.setName(request.getName());
        doctor.setPhone(request.getPhone());
        doctor.setSpecialization(request.getSpecialization());
        doctor.setDoctorCode(generateDoctorCode());

        Doctor savedDoctor = doctorRepository.save(doctor);
        
        OnboardingToken token = new OnboardingToken();
        token.setToken(UUID.randomUUID().toString().replace("-", ""));
        token.setUser(user);
        token.setExpiresAt(LocalDateTime.now().plusHours(24));
        token.setUsed(false);
        token = onboardingTokenRepository.save(token);
        
        emailService.sendOnboardingEmail(user, savedDoctor.getDoctorCode(), token, tempPassword);
        
        return savedDoctor;
    }

    @Transactional
    public Doctor updateDoctor(Long id, StaffSignupRequest request) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        doctor.setName(request.getName());
        doctor.setPhone(request.getPhone());
        doctor.setSpecialization(request.getSpecialization());

        User user = doctor.getUser();
        user.setEmail(request.getEmail());
        userRepository.save(user);

        return doctorRepository.save(doctor);
    }

    @Transactional
    public void deleteDoctor(Long id) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Doctor not found"));
        
        User user = doctor.getUser();
        doctorRepository.delete(doctor);
        userRepository.delete(user);
    }
    
    private String generateDoctorCode() {
        return "DOC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
    
    private String generateStrongPassword() {
        String upper = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        String lower = "abcdefghijklmnopqrstuvwxyz";
        String digits = "0123456789";
        String special = "!@#$%^&*()-_=+[]{}|;:,.<>?";
        String all = upper + lower + digits + special;
        StringBuilder sb = new StringBuilder();
        sb.append(randomChar(upper));
        sb.append(randomChar(lower));
        sb.append(randomChar(digits));
        sb.append(randomChar(special));
        for (int i = 0; i < 8; i++) {
            sb.append(randomChar(all));
        }
        return sb.toString();
    }
    
    private char randomChar(String source) {
        int idx = (int) (Math.random() * source.length());
        return source.charAt(idx);
    }
}
