package com.mediconnect.controller;

import com.mediconnect.dto.AppointmentDTO;
import com.mediconnect.dto.AppointmentEmailRequest;
import com.mediconnect.service.AppointmentService;
import com.mediconnect.service.EmailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/appointments")
@Slf4j
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final EmailService emailService;

    public AppointmentController(AppointmentService appointmentService, EmailService emailService) {
        this.appointmentService = appointmentService;
        this.emailService = emailService;
    }

    @PostMapping
    public ResponseEntity<AppointmentDTO> bookAppointment(
            @RequestBody AppointmentDTO appointmentDTO,
            Authentication authentication) {
        try {
            // For testing: use patientId from request body
            // In production, extract from JWT token
            AppointmentDTO booked = appointmentService.bookAppointment(
                    appointmentDTO.getPatientId(),
                    appointmentDTO
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(booked);
        } catch (Exception e) {
            log.error("Error booking appointment", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<AppointmentDTO>> getPatientAppointments(
            @PathVariable Long patientId) {
        List<AppointmentDTO> appointments = appointmentService.getPatientAppointments(patientId);
        return ResponseEntity.ok(appointments);
    }

    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<List<AppointmentDTO>> getDoctorAppointments(
            @PathVariable Long doctorId) {
        List<AppointmentDTO> appointments = appointmentService.getDoctorAppointments(doctorId);
        return ResponseEntity.ok(appointments);
    }

    @PutMapping("/{appointmentId}")
    public ResponseEntity<AppointmentDTO> updateAppointment(
            @PathVariable Long appointmentId,
            @RequestBody AppointmentDTO appointmentDTO) {
        try {
            AppointmentDTO updated = appointmentService.updateAppointment(appointmentId, appointmentDTO);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            log.error("Error updating appointment", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @DeleteMapping("/{appointmentId}")
    public ResponseEntity<Void> cancelAppointment(@PathVariable Long appointmentId) {
        try {
            appointmentService.cancelAppointment(appointmentId);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            log.error("Error cancelling appointment", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @PostMapping("/send-confirmation")
    public ResponseEntity<?> sendConfirmationEmail(@RequestBody AppointmentEmailRequest request) {
        try {
            emailService.sendAppointmentConfirmation(request);
            return ResponseEntity.ok("Confirmation email sent");
        } catch (Exception e) {
            log.error("Error sending confirmation email", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}
