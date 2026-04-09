package com.mediconnect.repository;

import com.mediconnect.entity.DoctorAvailability;
import com.mediconnect.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DoctorAvailabilityRepository extends JpaRepository<DoctorAvailability, Long> {
    List<DoctorAvailability> findByDoctor(Doctor doctor);
    List<DoctorAvailability> findByDoctorAndDayOfWeek(Doctor doctor, String dayOfWeek);
    List<DoctorAvailability> findByDoctorAndIsAvailableTrue(Doctor doctor);
}
