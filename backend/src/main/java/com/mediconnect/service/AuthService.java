package com.mediconnect.service;

import com.mediconnect.dto.AuthRequest;
import com.mediconnect.dto.AuthResponse;
import com.mediconnect.entity.User;
import com.mediconnect.entity.Patient;
import com.mediconnect.entity.Doctor;
import com.mediconnect.repository.UserRepository;
import com.mediconnect.repository.PatientRepository;
import com.mediconnect.repository.DoctorRepository;
import com.mediconnect.security.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PatientRepository patientRepository,
                      DoctorRepository doctorRepository, JwtUtil jwtUtil, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.jwtUtil = jwtUtil;
        this.passwordEncoder = passwordEncoder;
    }

    public AuthResponse signup(AuthRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .phone(request.getPhone())
                .role(User.Role.valueOf(request.getRole() != null ? request.getRole().toUpperCase() : "PATIENT"))
                .isActive(true)
                .build();

        user = userRepository.save(user);

        // Create role-specific profile. Do not block signup if profile tables have schema issues.
        try {
            if (user.getRole() == User.Role.PATIENT) {
                Patient patient = Patient.builder()
                        .user(user)
                        .build();
                patientRepository.save(patient);
            } else if (user.getRole() == User.Role.DOCTOR) {
                Doctor doctor = Doctor.builder()
                        .user(user)
                        .build();
                doctorRepository.save(doctor);
            }
        } catch (Exception profileEx) {
            log.error("Profile creation failed for user {}. Signup will continue.", user.getEmail(), profileEx);
        }

        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().toString());

        return AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole().toString())
                .userId(user.getId())
                .build();
    }

    public AuthResponse login(AuthRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid email or password");
        }

        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().toString());

        return AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole().toString())
                .userId(user.getId())
                .build();
    }
}
