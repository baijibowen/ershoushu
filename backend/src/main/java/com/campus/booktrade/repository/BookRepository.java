package com.campus.booktrade.repository;

import com.campus.booktrade.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    Page<Book> findByTypeAndStatus(String type, String status, Pageable pageable);

    Page<Book> findByUserIdAndType(Long userId, String type, Pageable pageable);

    Page<Book> findByUserId(Long userId, Pageable pageable);

    @Query("SELECT b FROM Book b WHERE b.type = :type AND b.status = :status " +
            "AND (:keyword IS NULL OR b.title LIKE %:keyword% OR b.author LIKE %:keyword% OR b.isbn LIKE %:keyword%) " +
            "AND (:minPrice IS NULL OR b.sellingPrice >= :minPrice) " +
            "AND (:maxPrice IS NULL OR b.sellingPrice <= :maxPrice) " +
            "AND (:conditionLevel IS NULL OR b.conditionLevel = :conditionLevel)")
    Page<Book> searchBooks(@Param("type") String type,
                           @Param("status") String status,
                           @Param("keyword") String keyword,
                           @Param("minPrice") Double minPrice,
                           @Param("maxPrice") Double maxPrice,
                           @Param("conditionLevel") String conditionLevel,
                           Pageable pageable);

    long countByTypeAndStatus(String type, String status);
}
