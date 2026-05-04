package com.campus.booktrade.repository;

import com.campus.booktrade.entity.DonationAuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DonationAuditLogRepository extends JpaRepository<DonationAuditLog, Long> {
    Page<DonationAuditLog> findByBookIdOrderByCreatedAtDesc(Long bookId, Pageable pageable);
}
