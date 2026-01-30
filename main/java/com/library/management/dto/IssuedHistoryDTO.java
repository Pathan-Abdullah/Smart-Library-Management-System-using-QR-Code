package com.library.management.dto;

import java.time.LocalDateTime;

public class IssuedHistoryDTO {

    private String studentName;
    private String rollNo;
    private String bookTitle;
    private LocalDateTime issueDate;
    private LocalDateTime returnDate;
    private Integer fineAmount;

    public IssuedHistoryDTO(
            String studentName,
            String rollNo,
            String bookTitle,
            LocalDateTime issueDate,
            LocalDateTime returnDate,
            Integer fineAmount
    ) {
        this.studentName = studentName;
        this.rollNo = rollNo;
        this.bookTitle = bookTitle;
        this.issueDate = issueDate;
        this.returnDate = returnDate;
        this.fineAmount = fineAmount;
    }

    public String getStudentName() { return studentName; }
    public String getRollNo() { return rollNo; }
    public String getBookTitle() { return bookTitle; }
    public LocalDateTime getIssueDate() { return issueDate; }
    public LocalDateTime getReturnDate() { return returnDate; }
    public Integer getFineAmount() { return fineAmount; }
}
