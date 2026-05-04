package com.campus.booktrade.service;

import com.campus.booktrade.dto.OrderDTO;
import com.campus.booktrade.dto.OrderRequest;
import com.campus.booktrade.entity.Book;
import com.campus.booktrade.entity.Order;
import com.campus.booktrade.entity.PlatformBalance;
import com.campus.booktrade.entity.Transaction;
import com.campus.booktrade.entity.User;
import com.campus.booktrade.repository.OrderRepository;
import com.campus.booktrade.repository.PlatformBalanceRepository;
import com.campus.booktrade.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.UUID;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private BookService bookService;

    @Autowired
    private UserService userService;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private PlatformBalanceRepository platformBalanceRepository;

    private static final BigDecimal PLATFORM_FEE_RATE = new BigDecimal("0.05");

    @Transactional
    public OrderDTO createOrder(OrderRequest request, User buyer) {
        Book book = bookService.findEntityById(request.getBookId());

        if (!"ON_SALE".equals(book.getStatus())) {
            throw new RuntimeException("该书籍已下架或已售出");
        }
        if (book.getUser().getId().equals(buyer.getId())) {
            throw new RuntimeException("不能购买自己发布的书籍");
        }

        BigDecimal orderAmount = book.getSellingPrice();

        if (orderAmount.compareTo(BigDecimal.ZERO) == 0) {
            bookService.updateBookStatus(book.getId(), "SOLD");
            Order order = Order.builder()
                    .orderNo(generateOrderNo())
                    .buyer(buyer)
                    .seller(book.getUser())
                    .book(book)
                    .orderAmount(BigDecimal.ZERO)
                    .platformFee(BigDecimal.ZERO)
                    .paymentMethod(request.getPaymentMethod())
                    .status("COMPLETED")
                    .paidAt(new Date())
                    .completedAt(new Date())
                    .build();
            order = orderRepository.save(order);
            return toDTO(order);
        }

        BigDecimal platformFee = orderAmount.multiply(PLATFORM_FEE_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal sellerIncome = orderAmount.subtract(platformFee);

        userService.deductBalance(buyer.getId(), orderAmount);
        userService.addBalance(book.getUser().getId(), sellerIncome, "卖书收入");

        Transaction buyerTx = Transaction.builder()
                .user(buyer)
                .transactionType("PURCHASE")
                .amount(orderAmount.negate())
                .description("购买书籍: " + book.getTitle())
                .build();
        transactionRepository.save(buyerTx);

        User seller = book.getUser();
        Transaction sellerTx = Transaction.builder()
                .user(seller)
                .transactionType("SELL_INCOME")
                .amount(sellerIncome)
                .description("出售书籍: " + book.getTitle())
                .build();
        transactionRepository.save(sellerTx);

        PlatformBalance pb = PlatformBalance.builder()
                .balanceType("PLATFORM_FEE")
                .amount(platformFee)
                .description("交易手续费: 订单" + book.getTitle())
                .build();
        platformBalanceRepository.save(pb);

        Order order = Order.builder()
                .orderNo(generateOrderNo())
                .buyer(buyer)
                .seller(book.getUser())
                .book(book)
                .orderAmount(orderAmount)
                .platformFee(platformFee)
                .paymentMethod(request.getPaymentMethod())
                .status("PAID")
                .paidAt(new Date())
                .build();
        order = orderRepository.save(order);

        bookService.updateBookStatus(book.getId(), "SOLD");

        return toDTO(order);
    }

    public OrderDTO getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("订单不存在"));
        return toDTO(order);
    }

    public Page<OrderDTO> getOrdersByBuyer(Long buyerId, Pageable pageable) {
        return orderRepository.findByBuyerId(buyerId, pageable).map(this::toDTO);
    }

    public Page<OrderDTO> getOrdersBySeller(Long sellerId, Pageable pageable) {
        return orderRepository.findBySellerId(sellerId, pageable).map(this::toDTO);
    }

    public Page<OrderDTO> getAllOrders(Pageable pageable) {
        return orderRepository.findAll(pageable).map(this::toDTO);
    }

    @Transactional
    public OrderDTO completeOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("订单不存在"));
        if (!"PAID".equals(order.getStatus())) {
            throw new RuntimeException("订单状态不正确");
        }
        order.setStatus("COMPLETED");
        order.setCompletedAt(new Date());
        order = orderRepository.save(order);
        return toDTO(order);
    }

    @Transactional
    public OrderDTO cancelOrder(Long id, User currentUser) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("订单不存在"));

        if (!"PENDING_PAY".equals(order.getStatus()) && !"PAID".equals(order.getStatus())) {
            throw new RuntimeException("订单状态不正确，无法取消");
        }

        boolean wasPaid = "PAID".equals(order.getStatus());

        if (wasPaid) {
            BigDecimal refundAmount = order.getOrderAmount();
            userService.addBalance(order.getBuyer().getId(), refundAmount, "订单取消退款");

            BigDecimal sellerDeduct = order.getOrderAmount().subtract(order.getPlatformFee());
            userService.deductBalance(order.getSeller().getId(), sellerDeduct);

            Transaction refundTx = Transaction.builder()
                    .user(order.getBuyer())
                    .transactionType("REFUND")
                    .amount(refundAmount)
                    .description("订单取消退款: " + order.getBook().getTitle())
                    .build();
            transactionRepository.save(refundTx);

            PlatformBalance pb = PlatformBalance.builder()
                    .balanceType("REFUND")
                    .amount(order.getPlatformFee().negate())
                    .description("订单取消退回手续费: " + order.getOrderNo())
                    .build();
            platformBalanceRepository.save(pb);

            bookService.updateBookStatus(order.getBook().getId(), "ON_SALE");
        }

        order.setStatus("CANCELLED");
        order.setCancelledAt(new Date());
        order = orderRepository.save(order);
        return toDTO(order);
    }

    @Transactional
    public OrderDTO forceRefund(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("订单不存在"));
        if (!"PAID".equals(order.getStatus())) {
            throw new RuntimeException("只能对已支付订单强制退款");
        }

        BigDecimal refundAmount = order.getOrderAmount();
        userService.addBalance(order.getBuyer().getId(), refundAmount, "平台强制退款");

        BigDecimal sellerDeduct = order.getOrderAmount().subtract(order.getPlatformFee());
        userService.deductBalance(order.getSeller().getId(), sellerDeduct);

        Transaction refundTx = Transaction.builder()
                .user(order.getBuyer())
                .transactionType("FORCE_REFUND")
                .amount(refundAmount)
                .description("平台强制退款: " + order.getBook().getTitle())
                .build();
        transactionRepository.save(refundTx);

        PlatformBalance pb = PlatformBalance.builder()
                .balanceType("FORCE_REFUND")
                .amount(order.getPlatformFee().negate())
                .description("强制退款退回手续费: " + order.getOrderNo())
                .build();
        platformBalanceRepository.save(pb);

        bookService.updateBookStatus(order.getBook().getId(), "ON_SALE");

        order.setStatus("CANCELLED");
        order.setCancelledAt(new Date());
        order = orderRepository.save(order);
        return toDTO(order);
    }

    private String generateOrderNo() {
        return "ORD" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();
    }

    private OrderDTO toDTO(Order order) {
        OrderDTO dto = new OrderDTO();
        dto.setId(order.getId());
        dto.setOrderNo(order.getOrderNo());
        dto.setBuyerId(order.getBuyer().getId());
        dto.setBuyerName(order.getBuyer().getName());
        dto.setSellerId(order.getSeller().getId());
        dto.setSellerName(order.getSeller().getName());
        dto.setBookId(order.getBook().getId());
        dto.setBookTitle(order.getBook().getTitle());
        String images = order.getBook().getImages();
        dto.setBookImage(images != null && !images.isEmpty() ? images.split(",")[0] : null);
        dto.setOrderAmount(order.getOrderAmount());
        dto.setPlatformFee(order.getPlatformFee());
        dto.setPaymentMethod(order.getPaymentMethod());
        dto.setStatus(order.getStatus());
        dto.setCreatedAt(order.getCreatedAt());
        dto.setPaidAt(order.getPaidAt());
        dto.setCompletedAt(order.getCompletedAt());
        dto.setCancelledAt(order.getCancelledAt());
        return dto;
    }
}
