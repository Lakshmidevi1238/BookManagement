package com.example.bookmanagement.BookManagement.controller;

import com.example.bookmanagement.BookManagement.dto.BookDto;
import com.example.bookmanagement.BookManagement.model.Book;
import com.example.bookmanagement.BookManagement.model.User;
import com.example.bookmanagement.BookManagement.repository.UserRepository;
import com.example.bookmanagement.BookManagement.service.BookService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/books")
@Validated
public class BookController {

    @Autowired
    private BookService bookService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // ---------------------------
    // Registration endpoint (public)
    // ---------------------------
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User incoming) {
        String uname = incoming.getUsername();
        String rawPass = incoming.getPassword();
        String role = incoming.getRole();

        if (uname == null || uname.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "username required");
        }
        if (rawPass == null || rawPass.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "password required");
        }
        if (role == null || (!role.equalsIgnoreCase("USER") && !role.equalsIgnoreCase("ADMIN"))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "role must be USER or ADMIN");
        }

        String normalized = uname.trim();

        if (userRepository.existsByUsername(normalized)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "username already exists");
        }

        String normalizedRole = role.trim().toUpperCase();

        // Enforce only one ADMIN
        if (normalizedRole.equals("ADMIN") && userRepository.existsByRole("ADMIN")) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("An ADMIN account already exists. Only one ADMIN is allowed.");
        }

        // encode the password
        String hashed = passwordEncoder.encode(rawPass);

        User u = new User();
        u.setUsername(normalized);
        u.setPassword(hashed);
        u.setRole(normalizedRole);

        User saved = userRepository.save(u);
        saved.setPassword(null); // hide password
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // ---------------------------
    // Book CRUD endpoints
    // ---------------------------

    // GET all books (USER or ADMIN)
    @GetMapping
    public ResponseEntity<List<Book>> getAllBooks() {
        List<Book> list = bookService.getAllBooks();
        return ResponseEntity.ok(list);
    }

    // GET book by id (USER or ADMIN)
    @GetMapping("/{id}")
    public ResponseEntity<Book> getBookById(@PathVariable Long id) {
        Book b = bookService.getBookById(id);
        return ResponseEntity.ok(b);
    }

    // POST create book (ADMIN only)
    @PostMapping
    public ResponseEntity<Book> createBook(@Valid @RequestBody BookDto dto) {
        Book b = new Book();
        b.setTitle(dto.getTitle());
        b.setAuthor(dto.getAuthor());
        b.setYearPublished(dto.getYearPublished());
        Book saved = bookService.saveBook(b);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // PUT update book (ADMIN only)
    @PutMapping("/{id}")
    public ResponseEntity<Book> updateBook(@PathVariable Long id, @Valid @RequestBody BookDto dto) {
        Book b = new Book();
        b.setTitle(dto.getTitle());
        b.setAuthor(dto.getAuthor());
        b.setYearPublished(dto.getYearPublished());
        Book updated = bookService.updateBook(id, b);
        return ResponseEntity.ok(updated);
    }

    // DELETE book (ADMIN only)
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteBook(@PathVariable Long id) {
        bookService.deleteBook(id);
        return ResponseEntity.noContent().build();
    }
}
