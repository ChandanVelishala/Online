package com.healthcare.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PrescriptionRequest {
    private Long patientId;
    private String notes;
    private List<MedicationDTO> medications;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MedicationDTO {
        private String name;
        private String dosage;
        private String frequency;
        private Integer duration;
    }
}
