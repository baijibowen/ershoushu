package com.campus.booktrade.service;

import com.campus.booktrade.dto.TransactionDTO;
import com.campus.booktrade.entity.PlatformBalance;
import com.campus.booktrade.entity.Transaction;
import com.campus.booktrade.entity.User;
import com.campus.booktrade.repository.PlatformBalanceRepository;
import com.campus.booktrade.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class TransactionService {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private PlatformBalanceRepository platformBalanceRepository;

    @Autowired
    private UserService userService;

    public Page<TransactionDTO> getTransactionsByUser(Long userId, Pageable pageable) {
        return transactionRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable).map(this::toDTO);
    }

    @Transactional
    public void recharge(Long userId, BigDecimal amount) {
        userService.addBalance(userId, amount, "余额充值");

        User user = userService.findEntityById(userId);
        Transaction tx = Transaction.builder()
                .user(user)
                .transactionType("RECHARGE")
                .amount(amount)
                .description("充值" + amount + "元")
                .build();
        transactionRepository.save(tx);
    }

    public BigDecimal getPlatformBalance() {
        return platformBalanceRepository.calculateTotalBalance();
    }

    public Page<PlatformBalance> getPlatformBalanceRecords(Pageable pageable) {
        return platformBalanceRepository.findAll(pageable);
    }

    private TransactionDTO toDTO(Transaction tx) {
        TransactionDTO dto = new TransactionDTO();
        dto.setId(tx.getId());
        dto.setUserId(tx.getUser().getId());
        dto.setTransactionType(tx.getTransactionType());
        dto.setAmount(tx.getAmount());
        dto.setRelatedId(tx.getRelatedId());
        dto.setDescription(tx.getDescription());
        dto.setCreatedAt(tx.getCreatedAt());
        return dto;
    }
}
