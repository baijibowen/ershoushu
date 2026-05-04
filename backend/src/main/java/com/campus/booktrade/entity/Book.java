package com.campus.booktrade.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;

@Data
@Entity
@Table(name = "book")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 100)
    private String author;

    @Column(length = 100)
    private String publisher;

    @Column(length = 20)
    private String isbn;

    @Column(name = "original_price", precision = 10, scale = 2)
    private BigDecimal originalPrice;

    @Column(name = "selling_price", precision = 10, scale = 2)
    private BigDecimal sellingPrice;

    @Column(name = "condition_level", length = 20)
    private String conditionLevel;

    @Column(length = 1000)
    private String images;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "trade_method", length = 20)
    private String tradeMethod;

    @Column(name = "contact_info", length = 100)
    private String contactInfo;

    @Column(name = "pickup_method", length = 50)
    private String pickupMethod;

    @Column(length = 10, nullable = false)
    @Builder.Default
    private String type = "SALE";

    @Column(length = 20, nullable = false)
    @Builder.Default
    private String status = "ON_SALE";

    @Column(name = "donate_reward_credit", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal donateRewardCredit = BigDecimal.ZERO;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Date createdAt;

    @Column(name = "updated_at")
    @Temporal(TemporalType.TIMESTAMP)
    private Date updatedAt;
}
