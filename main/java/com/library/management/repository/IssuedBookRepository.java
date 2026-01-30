package com.library.management.repository;

import com.library.management.dto.IssuedHistoryDTO;
import com.library.management.entity.IssuedBook;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface IssuedBookRepository extends JpaRepository<IssuedBook, Long> {
    @Query("""
            SELECT new com.library.management.dto.IssuedHistoryDTO(
                s.name,
                s.rollNo,
                b.title,
                ib.issueDate,
                ib.returnDate,
                ib.fineAmount
            )
            FROM IssuedBook ib
            JOIN Student s ON ib.studentId = s.id
            JOIN Book b ON ib.bookId = b.id
            ORDER BY ib.issueDate DESC
            """)
    List<IssuedHistoryDTO> getIssuedHistory();

    @Query("""
            SELECT b.title
            FROM IssuedBook ib
            JOIN Book b ON ib.bookId = b.id
            WHERE ib.studentId = :studentId
            AND ib.returnDate IS NULL
            """)
    List<String> findIssuedBooksByStudent(Long studentId);


    IssuedBook findTopByBookIdAndStudentIdAndReturnDateIsNull(
            Long bookId,
            Long studentId
    );

    IssuedBook findTopByBookIdAndStudentIdOrderByIssueDateDesc(Long bookId, Long studentId);
}
