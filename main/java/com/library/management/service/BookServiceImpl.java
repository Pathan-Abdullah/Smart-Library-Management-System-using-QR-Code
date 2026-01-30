package com.library.management.service;

import com.library.management.dto.IssuedHistoryDTO;
import com.library.management.entity.Book;
import com.library.management.entity.IssuedBook;
import com.library.management.repository.BookRepository;
import org.springframework.stereotype.Service;
import com.library.management.repository.IssuedBookRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final IssuedBookRepository issuedBookRepository;

    private static final int ALLOWED_DAYS = 7;
    private static final int FINE_PER_DAY = 5;


    public BookServiceImpl(BookRepository bookRepository,
                           IssuedBookRepository issuedBookRepository) {
        this.bookRepository = bookRepository;
        this.issuedBookRepository = issuedBookRepository;
    }

    @Override
    public Book addBook(Book book) {
        book.setIssued(false);   // ✅ FORCE DEFAULT
        return bookRepository.save(book);
    }


    @Override
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    @Override
    public List<Book> searchByTitle(String title) {
        return bookRepository.findByTitleContainingIgnoreCase(title);
    }


    @Override
    public Book getBookById(Long id) {
        return bookRepository.findById(id).orElse(null);
    }

    @Override
    public void deleteBook(Long id) {
        bookRepository.deleteById(id);
    }

    @Override
    public Book issueBookToStudent(Long bookId, Long studentId) {

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found"));

        if (book.isIssued()) {
            throw new RuntimeException("Book is already issued");
        }

        // Mark book as issued
        book.setIssued(true);
        bookRepository.save(book);

        IssuedBook issued = new IssuedBook();
        issued.setBookId(bookId);
        issued.setStudentId(studentId);

        LocalDateTime issueDate = LocalDateTime.now();
        issued.setIssueDate(issueDate);
        issued.setDueDate(issueDate.plusDays(7));
        issued.setFineAmount(0);

        issuedBookRepository.save(issued);

        return book;
    }


    @Override
    public IssuedBook returnBookFromStudent(Long bookId, Long studentId) {

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found"));

        if (!book.isIssued()) {
            throw new RuntimeException("Book is not issued");
        }

        IssuedBook issued = issuedBookRepository
                .findTopByBookIdAndStudentIdOrderByIssueDateDesc(bookId, studentId);

        if (issued == null || issued.getReturnDate() != null) {
            throw new RuntimeException("Book not issued to this student");
        }

        LocalDateTime now = LocalDateTime.now();
        issued.setReturnDate(now);

        int fine = 0;
        if (issued.getDueDate().isBefore(now)) {
            long days = java.time.Duration.between(
                    issued.getDueDate(), now).toDays();
            fine = (int) days * 10;
        }
        issued.setFineAmount(fine);

        issuedBookRepository.save(issued);

        book.setIssued(false);
        bookRepository.save(book);

        return issued;
    }




    @Override
    public List<IssuedHistoryDTO> getIssuedHistory() {
        return issuedBookRepository.getIssuedHistory();
    }

    @Override
    public long getTotalBooks() {
        return bookRepository.count();
    }

    @Override
    public long getIssuedBooks() {
        return bookRepository.countByIssued(true);
    }

    @Override
    public long getAvailableBooks() {
        return bookRepository.countByIssued(false);
    }
}
