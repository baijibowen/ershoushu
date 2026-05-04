package com.campus.booktrade.repository;

import com.campus.booktrade.entity.Message;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {
    Page<Message> findByBookIdOrderByCreatedAtDesc(Long bookId, Pageable pageable);
    Page<Message> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
}
