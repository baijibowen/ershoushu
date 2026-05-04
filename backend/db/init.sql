CREATE DATABASE IF NOT EXISTS campus_book_trade
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE campus_book_trade;

CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `student_id` VARCHAR(20) NOT NULL UNIQUE,
    `name` VARCHAR(50) NOT NULL,
    `password` VARCHAR(255) NOT NULL,
    `email` VARCHAR(100),
    `phone` VARCHAR(20),
    `avatar` VARCHAR(255),
    `balance` DECIMAL(10,2) DEFAULT 0.00,
    `role` VARCHAR(20) NOT NULL DEFAULT 'ROLE_USER',
    `status` VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `book` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `title` VARCHAR(200) NOT NULL,
    `author` VARCHAR(100),
    `publisher` VARCHAR(100),
    `isbn` VARCHAR(20),
    `original_price` DECIMAL(10,2),
    `selling_price` DECIMAL(10,2),
    `condition_level` VARCHAR(20),
    `images` VARCHAR(1000),
    `description` TEXT,
    `trade_method` VARCHAR(20),
    `contact_info` VARCHAR(100),
    `pickup_method` VARCHAR(50),
    `type` VARCHAR(10) NOT NULL DEFAULT 'SALE',
    `status` VARCHAR(20) NOT NULL DEFAULT 'ON_SALE',
    `donate_reward_credit` DECIMAL(10,2) DEFAULT 0.00,
    `user_id` BIGINT NOT NULL,
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME,
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `orders` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `order_no` VARCHAR(32) NOT NULL UNIQUE,
    `buyer_id` BIGINT NOT NULL,
    `seller_id` BIGINT NOT NULL,
    `book_id` BIGINT NOT NULL,
    `order_amount` DECIMAL(10,2) NOT NULL,
    `platform_fee` DECIMAL(10,2),
    `payment_method` VARCHAR(20),
    `status` VARCHAR(20) NOT NULL DEFAULT 'PENDING_PAY',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `paid_at` DATETIME,
    `completed_at` DATETIME,
    `cancelled_at` DATETIME,
    FOREIGN KEY (`buyer_id`) REFERENCES `user`(`id`),
    FOREIGN KEY (`seller_id`) REFERENCES `user`(`id`),
    FOREIGN KEY (`book_id`) REFERENCES `book`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `message` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `book_id` BIGINT NOT NULL,
    `user_id` BIGINT NOT NULL,
    `parent_id` BIGINT,
    `reply_to_id` BIGINT,
    `content` TEXT NOT NULL,
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`book_id`) REFERENCES `book`(`id`),
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `transaction` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `user_id` BIGINT NOT NULL,
    `transaction_type` VARCHAR(30) NOT NULL,
    `amount` DECIMAL(10,2) NOT NULL,
    `related_id` BIGINT,
    `description` VARCHAR(200),
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `platform_balance` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `balance_type` VARCHAR(30) NOT NULL,
    `amount` DECIMAL(10,2) NOT NULL,
    `related_id` BIGINT,
    `description` VARCHAR(200),
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `donation_audit_log` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `book_id` BIGINT NOT NULL,
    `auditor_id` BIGINT NOT NULL,
    `action` VARCHAR(20) NOT NULL,
    `remark` VARCHAR(500),
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`book_id`) REFERENCES `book`(`id`),
    FOREIGN KEY (`auditor_id`) REFERENCES `user`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO `user` (`student_id`, `name`, `password`, `email`, `phone`, `role`, `status`) VALUES
('admin', '系统管理员', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'admin@campus.edu', '13800000000', 'ROLE_ADMIN', 'ACTIVE');

INSERT INTO `user` (`student_id`, `name`, `password`, `email`, `phone`, `role`, `status`, `balance`) VALUES
('2021001', '张三', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'zhangsan@campus.edu', '13800000001', 'ROLE_USER', 'ACTIVE', 100.00),
('2021002', '李四', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'lisi@campus.edu', '13800000002', 'ROLE_USER', 'ACTIVE', 50.00);
