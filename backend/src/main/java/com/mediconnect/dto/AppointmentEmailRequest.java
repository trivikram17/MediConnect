package com.mediconnect.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppointmentEmailRequest {
    private String patientName;
    private String patientEmail;
    private String doctorName;
    private String specialty;
    private String appointmentDate;
    private String appointmentTime;
    private String serviceType;
    private Double fee;
}