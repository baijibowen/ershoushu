package com.campus.booktrade.service;

import com.campus.booktrade.dto.BookDTO;
import com.campus.booktrade.dto.BookRequest;
import com.campus.booktrade.entity.Book;
import com.campus.booktrade.entity.User;
import com.campus.booktrade.repository.BookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Service
public class BookService {

    @Autowired
    private BookRepository bookRepository;

    @Transactional
    public BookDTO createBook(BookRequest request, User user) {
        Book book = Book.builder()
                .title(request.getTitle())
                .author(request.getAuthor())
                .publisher(request.getPublisher())
                .isbn(request.getIsbn())
                .originalPrice(request.getOriginalPrice())
                .sellingPrice(request.getSellingPrice())
                .conditionLevel(request.getConditionLevel())
                .images(request.getImages())
                .description(request.getDescription())
                .tradeMethod(request.getTradeMethod())
                .contactInfo(request.getContactInfo())
                .pickupMethod(request.getPickupMethod())
                .type(request.getType())
                .user(user)
                .build();

        book.setStatus("ON_SALE");

        book = bookRepository.save(book);
        return toDTO(book);
    }

    public BookDTO getBookById(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("书籍不存在"));
        return toDTO(book);
    }

    public Page<BookDTO> searchBooks(String type, String keyword, Double minPrice,
                                      Double maxPrice, String conditionLevel, Pageable pageable) {
        return bookRepository.searchBooks(type, "ON_SALE", keyword, minPrice, maxPrice, conditionLevel, pageable)
                .map(this::toDTO);
    }

    public Page<BookDTO> getBooksByType(String type, Pageable pageable) {
        return bookRepository.findByTypeAndStatus(type, "ON_SALE", pageable).map(this::toDTO);
    }

    public Page<BookDTO> getBooksByUser(Long userId, String type, Pageable pageable) {
        if (type != null) {
            return bookRepository.findByUserIdAndType(userId, type, pageable).map(this::toDTO);
        }
        return bookRepository.findByUserId(userId, pageable).map(this::toDTO);
    }

    public Page<BookDTO> getAllBooks(Pageable pageable) {
        return bookRepository.findAll(pageable).map(this::toDTO);
    }

    @Transactional
    public void deleteBook(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("书籍不存在"));
        bookRepository.delete(book);
    }

    @Transactional
    public BookDTO updateBookStatus(Long id, String status) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("书籍不存在"));
        book.setStatus(status);
        book.setUpdatedAt(new Date());
        book = bookRepository.save(book);
        return toDTO(book);
    }

    public Book findEntityById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("书籍不存在"));
    }

    private BookDTO toDTO(Book book) {
        BookDTO dto = new BookDTO();
        dto.setId(book.getId());
        dto.setTitle(book.getTitle());
        dto.setAuthor(book.getAuthor());
        dto.setPublisher(book.getPublisher());
        dto.setIsbn(book.getIsbn());
        dto.setOriginalPrice(book.getOriginalPrice());
        dto.setSellingPrice(book.getSellingPrice());
        dto.setConditionLevel(book.getConditionLevel());
        dto.setImages(book.getImages());
        dto.setDescription(book.getDescription());
        dto.setTradeMethod(book.getTradeMethod());
        dto.setContactInfo(book.getContactInfo());
        dto.setPickupMethod(book.getPickupMethod());
        dto.setType(book.getType());
        dto.setStatus(book.getStatus());
        dto.setDonateRewardCredit(book.getDonateRewardCredit());
        if (book.getUser() != null) {
            dto.setUserId(book.getUser().getId());
            dto.setUserName(book.getUser().getName());
            dto.setUserStudentId(book.getUser().getStudentId());
            dto.setUserAvatar(book.getUser().getAvatar());
        }
        dto.setCreatedAt(book.getCreatedAt());
        return dto;
    }
}
