package com.healthcare.controller;

import com.healthcare.dto.LabTestRequest;
import com.healthcare.dto.PrescriptionRequest;
import com.healthcare.model.Appointment;
import com.healthcare.model.LabTest;
import com.healthcare.model.Prescription;
import com.healthcare.security.JwtUtil;
import com.healthcare.service.AppointmentService;
import com.healthcare.service.LabService;
import com.healthcare.service.PrescriptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/doctor")
@CrossOrigin(origins = "*")
public class DoctorController {

    @Autowired
    private AppointmentService appointmentService;

    @Autowired
    private PrescriptionService prescriptionService;

    @Autowired
    private LabService labService;

    @Autowired
    private JwtUtil jwtUtil;

    @GetMapping("/appointments")
    public ResponseEntity<List<Appointment>> getMyAppointments(@RequestHeader("Authorization") String token) {
        String jwt = token.substring(7);
        Long doctorId = jwtUtil.extractEntityId(jwt);
        return ResponseEntity.ok(appointmentService.getAppointmentsByDoctor(doctorId));
    }

    @GetMapping("/appointments/{id}")
    public ResponseEntity<Appointment> getAppointmentDetails(@PathVariable Long id) {
        return ResponseEntity.ok(appointmentService.getAppointmentById(id));
    }

    @PostMapping("/prescriptions")
    public ResponseEntity<Prescription> addPrescription(
            @RequestBody PrescriptionRequest request,
            @RequestHeader("Authorization") String token) {
        try {
            String jwt = token.substring(7);
            Long doctorId = jwtUtil.extractEntityId(jwt);
            
            Prescription prescription = prescriptionService.createPrescription(doctorId, request);
            return ResponseEntity.ok(prescription);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/lab-tests")
    public ResponseEntity<LabTest> requestLabTest(
            @RequestBody LabTestRequest request,
            @RequestHeader("Authorization") String token) {
        try {
            String jwt = token.substring(7);
            Long doctorId = jwtUtil.extractEntityId(jwt);
            
            LabTest labTest = labService.requestLabTest(doctorId, request);
            return ResponseEntity.ok(labTest);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/appointments/{id}/complete")
    public ResponseEntity<Appointment> completeAppointment(@PathVariable Long id) {
        try {
            Appointment appointment = appointmentService.updateAppointmentStatus(id, "COMPLETED");
            return ResponseEntity.ok(appointment);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
