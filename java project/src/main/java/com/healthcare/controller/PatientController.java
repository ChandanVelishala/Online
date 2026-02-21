package com.healthcare.controller;

import com.healthcare.dto.AppointmentRequest;
import com.healthcare.model.*;
import com.healthcare.security.JwtUtil;
import com.healthcare.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@RestController
@RequestMapping("/api/patient")
@CrossOrigin(origins = "*")
public class PatientController {

    @Autowired
    private PatientService patientService;

    @Autowired
    private AppointmentService appointmentService;

    @Autowired
    private PrescriptionService prescriptionService;

    @Autowired
    private LabService labService;

    @Autowired
    private BillService billService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private AdminService adminService;

    @GetMapping("/profile")
    public ResponseEntity<Patient> getProfile(@RequestHeader("Authorization") String token) {
        String jwt = token.substring(7);
        Long patientId = jwtUtil.extractEntityId(jwt);
        return ResponseEntity.ok(patientService.getPatientById(patientId));
    }

    @GetMapping("/doctors")
    public ResponseEntity<List<Doctor>> getAllDoctors() {
        return ResponseEntity.ok(adminService.getAllDoctors());
    }

    @PostMapping("/appointments")
    public ResponseEntity<Appointment> bookAppointment(
            @RequestBody AppointmentRequest request,
            @RequestHeader("Authorization") String token) {
        try {
            String jwt = token.substring(7);
            Long patientId = jwtUtil.extractEntityId(jwt);
            
            Appointment appointment = appointmentService.createAppointment(patientId, request);
            return ResponseEntity.ok(appointment);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/appointments")
    public ResponseEntity<List<Appointment>> getMyAppointments(@RequestHeader("Authorization") String token) {
        String jwt = token.substring(7);
        Long patientId = jwtUtil.extractEntityId(jwt);
        return ResponseEntity.ok(appointmentService.getAppointmentsByPatient(patientId));
    }

    @GetMapping("/prescriptions")
    public ResponseEntity<List<Prescription>> getMyPrescriptions(@RequestHeader("Authorization") String token) {
        String jwt = token.substring(7);
        Long patientId = jwtUtil.extractEntityId(jwt);
        return ResponseEntity.ok(prescriptionService.getPrescriptionsByPatient(patientId));
    }

    @GetMapping("/medications")
    public ResponseEntity<List<Medication>> getAllMedications(@RequestHeader("Authorization") String token) {
        String jwt = token.substring(7);
        Long patientId = jwtUtil.extractEntityId(jwt);
        return ResponseEntity.ok(patientService.getAllMedicationsByPatient(patientId));
    }

    @GetMapping("/lab-tests")
    public ResponseEntity<List<LabTest>> getMyLabTests(@RequestHeader("Authorization") String token) {
        String jwt = token.substring(7);
        Long patientId = jwtUtil.extractEntityId(jwt);
        return ResponseEntity.ok(labService.getLabTestsByPatient(patientId));
    }

    @GetMapping("/bills")
    public ResponseEntity<List<Bill>> getMyBills(@RequestHeader("Authorization") String token) {
        String jwt = token.substring(7);
        Long patientId = jwtUtil.extractEntityId(jwt);
        return ResponseEntity.ok(billService.getBillsByPatient(patientId));
    }

    @GetMapping("/bills/{id}/pdf")
    public ResponseEntity<Resource> downloadBillPdf(@PathVariable Long id) {
        try {
            Bill bill = billService.getBillById(id);
            Path filePath = Paths.get(bill.getPdfPath());
            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists() && resource.isReadable()) {
                return ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_PDF)
                        .header(HttpHeaders.CONTENT_DISPOSITION, 
                                "attachment; filename=\"" + resource.getFilename() + "\"")
                        .body(resource);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
