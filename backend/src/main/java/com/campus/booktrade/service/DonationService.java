package com.campus.booktrade.service;

import com.campus.booktrade.dto.AuditRequest;
import com.campus.booktrade.dto.BookDTO;
import com.campus.booktrade.entity.Book;
import com.campus.booktrade.entity.DonationAuditLog;
import com.campus.booktrade.entity.PlatformBalance;
import com.campus.booktrade.entity.Transaction;
import com.campus.booktrade.entity.User;
import com.campus.booktrade.repository.DonationAuditLogRepository;
import com.campus.booktrade.repository.PlatformBalanceRepository;
import com.campus.booktrade.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class DonationService {

    @Autowired
    private BookService bookService;

    @Autowired
    private UserService userService;

    @Autowired
    private DonationAuditLogRepository donationAuditLogRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private PlatformBalanceRepository platformBalanceRepository;

    @Transactional
    public BookDTO auditDonation(AuditRequest request, User auditor) {
        Book book = bookService.findEntityById(request.getBookId());

        if (!"DONATION".equals(book.getType())) {
            throw new RuntimeException("该书籍不是捐献类型");
        }
        if (!"PENDING_REVIEW".equals(book.getStatus())) {
            throw new RuntimeException("该捐献申请已处理");
        }

        DonationAuditLog log = DonationAuditLog.builder()
                .book(book)
                .auditor(auditor)
                .action(request.getAction())
                .remark(request.getRemark())
                .build();
        donationAuditLogRepository.save(log);

        if ("APPROVE".equals(request.getAction())) {
            bookService.updateBookStatus(book.getId(), "APPROVED");

            BigDecimal reward = book.getDonateRewardCredit() != null ? book.getDonateRewardCredit() : new BigDecimal("5.00");
            userService.addBalance(book.getUser().getId(), reward, "捐献奖励");

            Transaction tx = Transaction.builder()
                    .user(book.getUser())
                    .transactionType("DONATION_REWARD")
                    .amount(reward)
                    .description("捐献书籍奖励: " + book.getTitle())
                    .build();
            transactionRepository.save(tx);

            PlatformBalance pb = PlatformBalance.builder()
                    .balanceType("DONATION_REWARD")
                    .amount(reward.negate())
                    .relatedId(book.getId())
                    .description("捐献奖励支出: " + book.getTitle())
                    .build();
            platformBalanceRepository.save(pb);

            bookService.updateBookStatus(book.getId(), "STORED");
        } else if ("REJECT".equals(request.getAction())) {
            bookService.updateBookStatus(book.getId(), "REJECTED");
        }

        return bookService.getBookById(book.getId());
    }

    public Page<DonationAuditLog> getAuditLogs(Long bookId, Pageable pageable) {
        return donationAuditLogRepository.findByBookIdOrderByCreatedAtDesc(bookId, pageable);
    }
}
