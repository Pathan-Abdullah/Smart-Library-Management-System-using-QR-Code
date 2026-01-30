package com.library.management.service;

import com.library.management.dto.IssuedHistoryDTO;
import com.library.management.entity.Book;
import com.library.management.entity.IssuedBook;

import java.util.List;

public interface BookService {

    // 📊 Dashboard
    long getTotalBooks();
    long getIssuedBooks();
    long getAvailableBooks();

    // 📚 Books
    Book addBook(Book book);
    List<Book> getAllBooks();
    List<Book> searchByTitle(String title);
    Book getBookById(Long id);
    void deleteBook(Long id);

    // 🎓 Issue / Return (STUDENT-BASED)
    Book issueBookToStudent(Long bookId, Long studentId);
    IssuedBook returnBookFromStudent(Long bookId, Long studentId);

    // 📄 History
    List<IssuedHistoryDTO> getIssuedHistory();
}
