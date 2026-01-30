package com.library.management.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "issued_books")
public class IssuedBook {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "book_id", nullable = false)
    private Long bookId;

    private LocalDateTime issueDate = LocalDateTime.now();

    // ✅ NEW: Due date for fine calculation
    private LocalDateTime dueDate;

    private LocalDateTime returnDate;

    // ✅ NEW: Fine amount
    private Integer fineAmount = 0;

    // --------------------
    // BUSINESS LOGIC
    // --------------------
    public boolean isReturned() {
        return returnDate != null;
    }

    // --------------------
    // GETTERS
    // --------------------
    public Long getId() { return id; }
    public Long getStudentId() { return studentId; }
    public Long getBookId() { return bookId; }
    public LocalDateTime getIssueDate() { return issueDate; }
    public LocalDateTime getDueDate() { return dueDate; }
    public LocalDateTime getReturnDate() { return returnDate; }
    public Integer getFineAmount() { return fineAmount; }

    // --------------------
    // SETTERS
    // --------------------
    public void setId(Long id) { this.id = id; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public void setBookId(Long bookId) { this.bookId = bookId; }
    public void setIssueDate(LocalDateTime issueDate) { this.issueDate = issueDate; }
    public void setDueDate(LocalDateTime dueDate) { this.dueDate = dueDate; }
    public void setReturnDate(LocalDateTime returnDate) { this.returnDate = returnDate; }
    public void setFineAmount(Integer fineAmount) { this.fineAmount = fineAmount; }
}
