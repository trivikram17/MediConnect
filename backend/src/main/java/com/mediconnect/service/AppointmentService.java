package com.mediconnect.service;

import com.mediconnect.dto.AppointmentDTO;
import com.mediconnect.entity.Appointment;
import com.mediconnect.entity.Doctor;
import com.mediconnect.entity.Patient;
import com.mediconnect.repository.AppointmentRepository;
import com.mediconnect.repository.DoctorRepository;
import com.mediconnect.repository.PatientRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final EmailService emailService;

    public AppointmentService(AppointmentRepository appointmentRepository, PatientRepository patientRepository,
                             DoctorRepository doctorRepository, EmailService emailService) {
        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.emailService = emailService;
    }

    public AppointmentDTO bookAppointment(Long patientId, AppointmentDTO appointmentDTO) {
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new RuntimeException("Patient not found"));

        Doctor doctor = doctorRepository.findById(appointmentDTO.getDoctorId())
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        Appointment appointment = Appointment.builder()
                .patient(patient)
                .doctor(doctor)
                .appointmentDateTime(appointmentDTO.getAppointmentDateTime())
                .reason(appointmentDTO.getReason())
                .notes(appointmentDTO.getNotes())
                .consultationFee(doctor.getConsultationFee())
                .type(Appointment.Type.valueOf(appointmentDTO.getType() != null ? appointmentDTO.getType() : "CLINIC"))
                .build();

        appointment = appointmentRepository.save(appointment);

        // Send confirmation email
        emailService.sendAppointmentConfirmation(appointment);

        return convertToDTO(appointment);
    }

    public List<AppointmentDTO> getPatientAppointments(Long patientId) {
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new RuntimeException("Patient not found"));

        return appointmentRepository.findByPatient(patient).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<AppointmentDTO> getDoctorAppointments(Long doctorId) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        return appointmentRepository.findByDoctor(doctor).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public AppointmentDTO updateAppointment(Long appointmentId, AppointmentDTO appointmentDTO) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        appointment.setAppointmentDateTime(appointmentDTO.getAppointmentDateTime());
        appointment.setReason(appointmentDTO.getReason());
        appointment.setNotes(appointmentDTO.getNotes());
        appointment.setStatus(Appointment.Status.valueOf(appointmentDTO.getStatus()));

        appointment = appointmentRepository.save(appointment);
        return convertToDTO(appointment);
    }

    public void cancelAppointment(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        appointment.setStatus(Appointment.Status.CANCELLED);
        appointmentRepository.save(appointment);

        // Send cancellation email
        emailService.sendAppointmentCancellation(appointment);
    }

    public AppointmentDTO convertToDTO(Appointment appointment) {
        return AppointmentDTO.builder()
                .id(appointment.getId())
                .patientId(appointment.getPatient().getId())
                .doctorId(appointment.getDoctor().getId())
                .patientName(appointment.getPatient().getUser().getFullName())
                .patientEmail(appointment.getPatient().getUser().getEmail())
                .doctorName(appointment.getDoctor().getUser().getFullName())
                .doctorSpecialty(appointment.getDoctor().getSpecialty())
                .appointmentDateTime(appointment.getAppointmentDateTime())
                .durationMinutes(appointment.getDurationMinutes())
                .status(appointment.getStatus().toString())
                .reason(appointment.getReason())
                .notes(appointment.getNotes())
                .consultationFee(appointment.getConsultationFee())
                .type(appointment.getType().toString())
                .meetingLink(appointment.getMeetingLink())
                .createdAt(appointment.getCreatedAt())
                .updatedAt(appointment.getUpdatedAt())
                .build();
    }
}
