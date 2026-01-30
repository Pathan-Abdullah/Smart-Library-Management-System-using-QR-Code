package com.library.management.controller;

import com.library.management.dto.IssuedHistoryDTO;
import com.library.management.dto.ReturnResponseDTO;
import com.library.management.entity.Book;
import com.library.management.entity.IssuedBook;
import com.library.management.service.BookService;
import com.library.management.service.QRCodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/books")
@CrossOrigin(origins = "*") // allow frontend calls
public class BookController {

    @Autowired
    private BookService bookService;

    @Autowired
    private QRCodeService qrCodeService;

    @GetMapping("/dashboard")
    public Map<String, Long> getDashboardStats() {
        Map<String, Long> stats = new HashMap<>();
        stats.put("total", bookService.getTotalBooks());
        stats.put("issued", bookService.getIssuedBooks());
        stats.put("available", bookService.getAvailableBooks());
        return stats;
    }

    @GetMapping("/search")
    public List<Book> searchBooks(@RequestParam String title) {
        return bookService.searchByTitle(title);
    }

    @GetMapping("/qrcode/{id}")
    public ResponseEntity<byte[]> getBookQRCode(@PathVariable Long id) throws Exception {
        Book book = bookService.getBookById(id);
        if (book == null) {
            return ResponseEntity.notFound().build();
        }

        byte[] qrImage = qrCodeService.generateQRCodeImage(
                "BOOK_ID:" + book.getId(), 200, 200);

        return ResponseEntity.ok()
                .header("Content-Type", "image/png")
                .body(qrImage);
    }

    // 1️⃣ Add a book
    @PostMapping
    public Book addBook(@RequestBody Book book) {
        return bookService.addBook(book);
    }

    // 2️⃣ Get all books
    @GetMapping
    public List<Book> getAllBooks() {
        return bookService.getAllBooks();
    }

    // 3️⃣ Get book by ID
    @GetMapping("/{id}")
    public Book getBookById(@PathVariable Long id) {
        return bookService.getBookById(id);
    }

    // 4️⃣ Delete book
    @DeleteMapping("/{id}")
    public void deleteBook(@PathVariable Long id) {
        bookService.deleteBook(id);
    }

    // ✅ FIXED: Issue book with proper error handling
    @PutMapping("/issue/{bookId}")
    public ResponseEntity<?> issueBook(
            @PathVariable Long bookId,
            @RequestParam(required = false) Long studentId) {

        if (studentId == null) {
            return ResponseEntity
                    .badRequest()
                    .body("Student ID is required to issue a book");
        }

        Book book = bookService.issueBookToStudent(bookId, studentId);

        if (book == null) {
            return ResponseEntity
                    .badRequest()
                    .body("Book is already issued or does not exist");
        }

        return ResponseEntity.ok(book);
    }


    @PutMapping("/return/{bookId}")
    public ResponseEntity<?> returnBook(
            @PathVariable Long bookId,
            @RequestParam Long studentId) {

        try {
            IssuedBook issued = bookService.returnBookFromStudent(bookId, studentId);

            ReturnResponseDTO response = new ReturnResponseDTO(
                    "Book returned successfully",
                    issued.getFineAmount()
            );

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }




    @GetMapping("/history")
    public List<IssuedHistoryDTO> getIssuedHistory() {
        return bookService.getIssuedHistory();
    }
}
