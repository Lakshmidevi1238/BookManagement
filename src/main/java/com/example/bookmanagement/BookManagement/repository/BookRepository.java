package com.example.bookmanagement.BookManagement.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.bookmanagement.BookManagement.model.Book;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {
    // additional query methods (if needed) go here, e.g.
    // List<Book> findByAuthor(String author);
}
