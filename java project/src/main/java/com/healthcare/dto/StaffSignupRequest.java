package com.healthcare.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StaffSignupRequest {
    private String username;
    private String password;
    private String email;
    private String role; // ADMIN, DOCTOR, LAB_STAFF
    private String name;
    private String phone;
    private String specialization; // For Doctor only
}
