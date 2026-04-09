package com.mediconnect.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DoctorDTO {
    private Long id;
    private Long userId;
    private String fullName;
    private String email;
    private String phone;
    private String specialty;
    private String qualifications;
    private Integer experienceYears;
    private Double consultationFee;
    private Double rating;
    private Integer totalReviews;
    private String bio;
    private String licenseNumber;
    private Boolean isAvailable;
}
