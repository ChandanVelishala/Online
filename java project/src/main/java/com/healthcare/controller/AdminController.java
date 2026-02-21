package com.healthcare.controller;

import com.healthcare.dto.BillRequest;
import com.healthcare.dto.StaffSignupRequest;
import com.healthcare.model.Appointment;
import com.healthcare.model.Bill;
import com.healthcare.model.Doctor;
import com.healthcare.security.JwtUtil;
import com.healthcare.service.AdminService;
import com.healthcare.service.AppointmentService;
import com.healthcare.service.BillService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private AppointmentService appointmentService;

    @Autowired
    private BillService billService;

    @Autowired
    private JwtUtil jwtUtil;

    // Doctor Management
    @GetMapping("/doctors")
    public ResponseEntity<List<Doctor>> getAllDoctors() {
        return ResponseEntity.ok(adminService.getAllDoctors());
    }

    @PostMapping("/doctors")
    public ResponseEntity<Doctor> addDoctor(@RequestBody StaffSignupRequest request) {
        try {
            Doctor doctor = adminService.addDoctor(request);
            return ResponseEntity.ok(doctor);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/doctors/{id}")
    public ResponseEntity<Doctor> updateDoctor(@PathVariable Long id, @RequestBody StaffSignupRequest request) {
        try {
            Doctor doctor = adminService.updateDoctor(id, request);
            return ResponseEntity.ok(doctor);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/doctors/{id}")
    public ResponseEntity<Void> deleteDoctor(@PathVariable Long id) {
        try {
            adminService.deleteDoctor(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Appointment Management
    @GetMapping("/appointments")
    public ResponseEntity<List<Appointment>> getAllAppointments() {
        return ResponseEntity.ok(appointmentService.getAllAppointments());
    }

    @GetMapping("/appointments/pending")
    public ResponseEntity<List<Appointment>> getPendingAppointments() {
        return ResponseEntity.ok(appointmentService.getPendingAppointments());
    }

    @PostMapping("/appointments/{id}/assign")
    public ResponseEntity<Appointment> assignAppointment(
            @PathVariable Long id, 
            @RequestParam Long doctorId,
            @RequestHeader("Authorization") String token) {
        try {
            String jwt = token.substring(7);
            Long adminId = jwtUtil.extractEntityId(jwt);
            
            Appointment appointment = appointmentService.assignDoctor(id, doctorId, adminId);
            return ResponseEntity.ok(appointment);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Bill Management
    @PostMapping("/appointments/{id}/bill")
    public ResponseEntity<Bill> generateAppointmentBill(@PathVariable Long id, @RequestBody BillRequest request) {
        try {
            Bill bill = billService.generateAppointmentBill(id, request);
            return ResponseEntity.ok(bill);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
