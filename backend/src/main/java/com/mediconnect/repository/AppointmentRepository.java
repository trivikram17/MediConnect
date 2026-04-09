package com.mediconnect.repository;

import com.mediconnect.entity.Appointment;
import com.mediconnect.entity.Patient;
import com.mediconnect.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByPatient(Patient patient);
    List<Appointment> findByDoctor(Doctor doctor);
    List<Appointment> findByPatientAndStatus(Patient patient, Appointment.Status status);

    @Query("SELECT a FROM Appointment a WHERE a.doctor = :doctor AND a.appointmentDateTime BETWEEN :startDate AND :endDate")
    List<Appointment> findDoctorAppointmentsByDateRange(
        @Param("doctor") Doctor doctor,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );

    @Query("SELECT a FROM Appointment a WHERE a.patient = :patient AND a.appointmentDateTime < CURRENT_TIMESTAMP")
    List<Appointment> findPatientPastAppointments(@Param("patient") Patient patient);

    @Query("SELECT a FROM Appointment a WHERE a.patient = :patient AND a.appointmentDateTime >= CURRENT_TIMESTAMP AND a.status != 'CANCELLED'")
    List<Appointment> findPatientUpcomingAppointments(@Param("patient") Patient patient);
}
