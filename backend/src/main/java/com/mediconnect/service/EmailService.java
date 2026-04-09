package com.mediconnect.service;

import com.mediconnect.dto.AppointmentEmailRequest;
import com.mediconnect.entity.Appointment;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

@Service
@Slf4j
public class EmailService {

    private final HttpClient httpClient;
    private final String resendApiKey;
    private final String resendApiUrl;
    
    @Value("${resend.from-email:onboarding@resend.dev}")
    private String fromEmail;
    
    @Value("${resend.from-name:MediConnect}")
    private String fromName;

    public EmailService(
            @Value("${resend.api-key:}") String resendApiKey,
            @Value("${resend.api-url:https://api.resend.com/emails}") String resendApiUrl
    ) {
        int keyLength = resendApiKey != null ? resendApiKey.trim().length() : 0;
        log.info("Resend API key loaded: {} (length={})", keyLength > 0, keyLength);
        this.httpClient = HttpClient.newHttpClient();
        this.resendApiKey = resendApiKey != null ? resendApiKey.trim() : "";
        this.resendApiUrl = resendApiUrl;
    }

    public void sendAppointmentConfirmation(Appointment appointment) {
        try {
            String toEmail = appointment.getPatient().getUser().getEmail();
            String subject = "Appointment Confirmation - MediConnect";
            String text = buildAppointmentConfirmationText(appointment);
            
            sendEmail(toEmail, subject, text);
            log.info("Appointment confirmation email sent to: {}", toEmail);
        } catch (Exception e) {
            log.error("Error sending appointment confirmation email", e);
        }
    }

    public void sendAppointmentCancellation(Appointment appointment) {
        try {
            String toEmail = appointment.getPatient().getUser().getEmail();
            String subject = "Appointment Cancelled - MediConnect";
            String text = buildAppointmentCancellationText(appointment);
            
            sendEmail(toEmail, subject, text);
            log.info("Appointment cancellation email sent to: {}", toEmail);
        } catch (Exception e) {
            log.error("Error sending appointment cancellation email", e);
        }
    }

    public void sendAppointmentConfirmation(AppointmentEmailRequest request) {
        try {
            String subject = "Appointment Confirmation - MediConnect";
            String text = buildAppointmentConfirmationText(request);

            sendEmail(request.getPatientEmail(), subject, text);
            log.info("Appointment confirmation email sent to: {}", request.getPatientEmail());
        } catch (Exception e) {
            log.error("Error sending appointment confirmation email", e);
            throw new RuntimeException("Failed to send confirmation email: " + e.getMessage(), e);
        }
    }

    private void sendEmail(String toEmail, String subject, String text) throws IOException {
        if (resendApiKey.isBlank()) {
            throw new IOException("Resend API key is missing");
        }

        String from = buildFromAddress();
        String payload = buildResendPayload(from, toEmail, subject, text);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(resendApiUrl))
                .header("Authorization", "Bearer " + resendApiKey)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(payload, StandardCharsets.UTF_8))
                .build();

        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            int status = response.statusCode();
            if (status < 200 || status >= 300) {
                log.error("Resend API error: {} - {}", status, response.body());
                throw new IOException("Failed to send email via Resend: " + status);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Resend request interrupted", e);
        }
    }

    private String buildFromAddress() {
        if (fromName == null || fromName.isBlank()) {
            return fromEmail;
        }
        return fromName.trim() + " <" + fromEmail + ">";
    }

    private String buildResendPayload(String from, String toEmail, String subject, String text) {
        return "{" +
                "\"from\":\"" + jsonEscape(from) + "\"," +
                "\"to\":[\"" + jsonEscape(toEmail) + "\"]," +
                "\"subject\":\"" + jsonEscape(subject) + "\"," +
                "\"text\":\"" + jsonEscape(text) + "\"" +
                "}";
    }

    private String jsonEscape(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    private String buildAppointmentConfirmationText(Appointment appointment) {
        return String.format(
                "Dear %s,\n\n" +
                "Your appointment has been confirmed.\n\n" +
                "Doctor: %s (%s)\n" +
                "Date & Time: %s\n" +
                "Duration: %d minutes\n" +
                "Consultation Fee: Rs. %.2f\n" +
                "Type: %s\n\n" +
                "Please arrive 10 minutes before your scheduled appointment.\n\n" +
                "Best regards,\n" +
                "MediConnect Team",
                appointment.getPatient().getUser().getFullName(),
                appointment.getDoctor().getUser().getFullName(),
                appointment.getDoctor().getSpecialty(),
                appointment.getAppointmentDateTime(),
                appointment.getDurationMinutes(),
                appointment.getConsultationFee(),
                appointment.getType()
        );
    }

    private String buildAppointmentCancellationText(Appointment appointment) {
        return String.format(
                "Dear %s,\n\n" +
                "Your appointment has been cancelled.\n\n" +
                "Doctor: %s (%s)\n" +
                "Scheduled Date & Time: %s\n\n" +
                "If you need to reschedule, please book a new appointment.\n\n" +
                "Best regards,\n" +
                "MediConnect Team",
                appointment.getPatient().getUser().getFullName(),
                appointment.getDoctor().getUser().getFullName(),
                appointment.getDoctor().getSpecialty(),
                appointment.getAppointmentDateTime()
        );
    }

    private String buildAppointmentConfirmationText(AppointmentEmailRequest request) {
        return String.format(
                "Dear %s,\n\n" +
                "Your appointment has been confirmed.\n\n" +
                "Doctor: %s (%s)\n" +
                "Date: %s\n" +
                "Time: %s\n" +
                "Service: %s\n" +
                "Consultation Fee: Rs. %.2f\n\n" +
                "Please arrive 10 minutes before your scheduled appointment.\n\n" +
                "Best regards,\n" +
                "MediConnect Team",
                request.getPatientName(),
                request.getDoctorName(),
                request.getSpecialty(),
                request.getAppointmentDate(),
                request.getAppointmentTime(),
                request.getServiceType(),
                request.getFee() != null ? request.getFee() : 0.0
        );
    }
}
