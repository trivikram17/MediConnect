package com.mediconnect.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppointmentDTO {
    private Long id;
    private Long patientId;
    private Long doctorId;
    private String patientName;
    private String patientEmail;
    private String doctorName;
    private String doctorSpecialty;
    private LocalDateTime appointmentDateTime;
    private Integer durationMinutes;
    private String status;
    private String reason;
    private String notes;
    private Double consultationFee;
    private String type;
    private String meetingLink;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
