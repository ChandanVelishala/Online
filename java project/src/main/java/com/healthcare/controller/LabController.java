package com.healthcare.controller;

import com.healthcare.dto.BillRequest;
import com.healthcare.model.Bill;
import com.healthcare.model.LabTest;
import com.healthcare.security.JwtUtil;
import com.healthcare.service.BillService;
import com.healthcare.service.LabService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/lab")
@CrossOrigin(origins = "*")
public class LabController {

    @Autowired
    private LabService labService;

    @Autowired
    private BillService billService;

    @Autowired
    private JwtUtil jwtUtil;

    @GetMapping("/tests")
    public ResponseEntity<List<LabTest>> getAllTests() {
        return ResponseEntity.ok(labService.getAllLabTests());
    }

    @GetMapping("/tests/pending")
    public ResponseEntity<List<LabTest>> getPendingTests() {
        return ResponseEntity.ok(labService.getPendingLabTests());
    }

    @GetMapping("/tests/{id}")
    public ResponseEntity<LabTest> getTestById(@PathVariable Long id) {
        return ResponseEntity.ok(labService.getLabTestById(id));
    }

    @PutMapping("/tests/{id}/results")
    public ResponseEntity<LabTest> uploadResults(
            @PathVariable Long id,
            @RequestParam String results,
            @RequestParam(required = false) MultipartFile file,
            @RequestHeader("Authorization") String token) {
        try {
            String jwt = token.substring(7);
            Long labStaffId = jwtUtil.extractEntityId(jwt);
            
            LabTest labTest = labService.uploadResults(id, labStaffId, results, file);
            return ResponseEntity.ok(labTest);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/tests/{id}/bill")
    public ResponseEntity<Bill> generateLabBill(@PathVariable Long id, @RequestBody BillRequest request) {
        try {
            Bill bill = billService.generateLabBill(id, request);
            return ResponseEntity.ok(bill);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/tests/{id}/status")
    public ResponseEntity<LabTest> updateTestStatus(@PathVariable Long id, @RequestParam String status) {
        try {
            LabTest labTest = labService.updateLabTestStatus(id, status);
            return ResponseEntity.ok(labTest);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
