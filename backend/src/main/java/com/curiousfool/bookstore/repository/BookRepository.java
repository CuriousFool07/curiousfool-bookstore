package com.curiousfool.bookstore.repository;

import com.curiousfool.bookstore.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for Book entity – supports search and category filter.
 */
@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    // Search books by title or author (case-insensitive)
    @Query("SELECT b FROM Book b WHERE LOWER(b.title) LIKE LOWER(CONCAT('%', :query, '%')) " +
           "OR LOWER(b.author) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Book> searchBooks(@Param("query") String query);

    // Filter books by category (case-insensitive)
    List<Book> findByCategoryIgnoreCase(String category);
}
