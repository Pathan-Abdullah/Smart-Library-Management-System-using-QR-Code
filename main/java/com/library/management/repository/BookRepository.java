package com.library.management.repository;

import com.library.management.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {

    // 🔎 Search by title (case-insensitive)
    List<Book> findByTitleContainingIgnoreCase(String title);
    long countByIssued(boolean issued);
}

