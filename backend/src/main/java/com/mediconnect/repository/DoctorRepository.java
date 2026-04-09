package com.mediconnect.repository;

import com.mediconnect.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Long> {
    Optional<Doctor> findByUserId(Long userId);
    List<Doctor> findBySpecialty(String specialty);
    List<Doctor> findByRatingGreaterThanEqual(Double rating);

    @Query("SELECT d FROM Doctor d WHERE d.specialty LIKE %:query% OR d.user.fullName LIKE %:query%")
    List<Doctor> searchDoctors(@Param("query") String query);

    List<Doctor> findByIsAvailableTrue();
}
