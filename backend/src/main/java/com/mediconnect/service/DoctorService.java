package com.mediconnect.service;

import com.mediconnect.dto.DoctorDTO;
import com.mediconnect.entity.Doctor;
import com.mediconnect.entity.User;
import com.mediconnect.repository.DoctorRepository;
import com.mediconnect.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;

    public DoctorService(DoctorRepository doctorRepository, UserRepository userRepository) {
        this.doctorRepository = doctorRepository;
        this.userRepository = userRepository;
    }

    public List<DoctorDTO> getAllDoctors() {
        return doctorRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public DoctorDTO getDoctorById(Long id) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Doctor not found"));
        return convertToDTO(doctor);
    }

    public List<DoctorDTO> searchDoctors(String query) {
        return doctorRepository.searchDoctors(query).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<DoctorDTO> getDoctorsBySpecialty(String specialty) {
        return doctorRepository.findBySpecialty(specialty).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<DoctorDTO> getDoctorsByRating(Double minRating) {
        return doctorRepository.findByRatingGreaterThanEqual(minRating).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public DoctorDTO updateDoctorProfile(Long doctorId, DoctorDTO doctorDTO) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        doctor.setSpecialty(doctorDTO.getSpecialty());
        doctor.setQualifications(doctorDTO.getQualifications());
        doctor.setExperienceYears(doctorDTO.getExperienceYears());
        doctor.setConsultationFee(doctorDTO.getConsultationFee());
        doctor.setBio(doctorDTO.getBio());
        doctor.setLicenseNumber(doctorDTO.getLicenseNumber());

        doctor = doctorRepository.save(doctor);
        return convertToDTO(doctor);
    }

    public DoctorDTO convertToDTO(Doctor doctor) {
        User user = doctor.getUser();
        return DoctorDTO.builder()
                .id(doctor.getId())
                .userId(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .specialty(doctor.getSpecialty())
                .qualifications(doctor.getQualifications())
                .experienceYears(doctor.getExperienceYears())
                .consultationFee(doctor.getConsultationFee())
                .rating(doctor.getRating())
                .totalReviews(doctor.getTotalReviews())
                .bio(doctor.getBio())
                .licenseNumber(doctor.getLicenseNumber())
                .isAvailable(doctor.getIsAvailable())
                .build();
    }
}
