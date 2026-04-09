package com.mediconnect.repository;

import com.mediconnect.entity.ContactInquiry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ContactInquiryRepository extends JpaRepository<ContactInquiry, Long> {
    List<ContactInquiry> findByStatus(ContactInquiry.Status status);
    List<ContactInquiry> findByEmail(String email);
}
