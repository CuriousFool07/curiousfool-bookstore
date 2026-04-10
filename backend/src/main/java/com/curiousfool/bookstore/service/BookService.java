package com.curiousfool.bookstore.service;

import com.curiousfool.bookstore.model.Book;
import com.curiousfool.bookstore.repository.BookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service for book-related operations: fetch, search, filter by category.
 */
@Service
public class BookService {

    @Autowired
    private BookRepository bookRepository;

    /**
     * Fetch all available books.
     */
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    /**
     * Fetch a single book by ID.
     * Throws RuntimeException if not found.
     */
    public Book getBookById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + id));
    }

    /**
     * Search books by title or author keyword (case-insensitive).
     */
    public List<Book> searchBooks(String query) {
        return bookRepository.searchBooks(query);
    }

    /**
     * Filter books by category.
     */
    public List<Book> getBooksByCategory(String category) {
        return bookRepository.findByCategoryIgnoreCase(category);
    }

    /**
     * Add a new book (admin use).
     */
    public Book addBook(Book book) {
        return bookRepository.save(book);
    }
}
