package com.example.bookmanagement.BookManagement.service;

import java.util.List;

import com.example.bookmanagement.BookManagement.model.Book;

public interface BookService {
    List<Book> getAllBooks();
    Book getBookById(Long id);
    Book saveBook(Book book);
    Book updateBook(Long id, Book book);
    void deleteBook(Long id);
}
