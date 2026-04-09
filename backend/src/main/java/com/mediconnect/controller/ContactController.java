package com.mediconnect.controller;

import com.mediconnect.entity.ContactInquiry;
import com.mediconnect.repository.ContactInquiryRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/contact")
@Slf4j
public class ContactController {

    private final ContactInquiryRepository contactInquiryRepository;

    public ContactController(ContactInquiryRepository contactInquiryRepository) {
        this.contactInquiryRepository = contactInquiryRepository;
    }

    @PostMapping
    public ResponseEntity<ContactInquiry> submitInquiry(@RequestBody Map<String, String> request) {
        try {
            ContactInquiry inquiry = ContactInquiry.builder()
                    .name(request.get("name"))
                    .email(request.get("email"))
                    .phone(request.get("phone"))
                    .subject(request.get("subject"))
                    .message(request.get("message"))
                    .status(ContactInquiry.Status.PENDING)
                    .build();

            ContactInquiry saved = contactInquiryRepository.save(inquiry);
            log.info("Contact inquiry submitted: {}", saved.getEmail());
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (Exception e) {
            log.error("Error submitting contact inquiry", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @GetMapping
    public ResponseEntity<List<ContactInquiry>> getAllInquiries() {
        List<ContactInquiry> inquiries = contactInquiryRepository.findAll();
        return ResponseEntity.ok(inquiries);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ContactInquiry> getInquiryById(@PathVariable Long id) {
        return contactInquiryRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
