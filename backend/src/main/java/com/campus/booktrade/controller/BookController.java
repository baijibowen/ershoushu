package com.campus.booktrade.controller;

import com.campus.booktrade.dto.*;
import com.campus.booktrade.entity.User;
import com.campus.booktrade.service.BookService;
import com.campus.booktrade.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/books")
public class BookController {

    @Autowired
    private BookService bookService;

    @Autowired
    private UserService userService;

    @PostMapping
    public ApiResponse<BookDTO> createBook(@Valid @RequestBody BookRequest request,
                                            @AuthenticationPrincipal String studentId) {
        User user = userService.findEntityById(
                userService.getUserByStudentId(studentId).getId());
        return ApiResponse.success(bookService.createBook(request, user));
    }

    @GetMapping("/{id}")
    public ApiResponse<BookDTO> getBook(@PathVariable Long id) {
        return ApiResponse.success(bookService.getBookById(id));
    }

    @GetMapping
    public ApiResponse<Page<BookDTO>> searchBooks(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) String conditionLevel,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<BookDTO> result;
        if (keyword != null || minPrice != null || maxPrice != null || conditionLevel != null) {
            String searchType = type != null ? type : "SALE";
            result = bookService.searchBooks(searchType, keyword, minPrice, maxPrice,
                    conditionLevel, PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
        } else if (type != null) {
            result = bookService.getBooksByType(type,
                    PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
        } else {
            result = bookService.getAllBooks(
                    PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
        }
        return ApiResponse.success(result);
    }

    @GetMapping("/my")
    public ApiResponse<Page<BookDTO>> getMyBooks(
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal String studentId) {
        UserDTO user = userService.getUserByStudentId(studentId);
        Page<BookDTO> result = bookService.getBooksByUser(user.getId(), type,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
        return ApiResponse.success(result);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> deleteBook(@PathVariable Long id) {
        bookService.deleteBook(id);
        return ApiResponse.success("删除成功", null);
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<BookDTO> updateBookStatus(@PathVariable Long id,
                                                   @RequestParam String status) {
        return ApiResponse.success(bookService.updateBookStatus(id, status));
    }
}
