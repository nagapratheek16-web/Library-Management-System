package com.example.library.controller;

import com.example.library.model.*;
import com.example.library.repo.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.core.Authentication;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api")
public class BookDetailController {

    private final BookRepository books;
    private final UserRepository users;
    private final StudentRepository students;
    private final BorrowRecordRepository borrowRecords;
    private final WishlistRepository wishlists;
    private final ReviewRepository reviews;
    private final ReadingProgressRepository readingProgress;

    public BookDetailController(BookRepository b, UserRepository u, StudentRepository s,
            BorrowRecordRepository br, WishlistRepository w, ReviewRepository r, ReadingProgressRepository rp) {
        books = b; users = u; students = s; borrowRecords = br; wishlists = w; reviews = r; readingProgress = rp;
    }

    @GetMapping("/books/{id}")
    public Book getBook(@PathVariable String id) {
        return books.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found"));
    }

    @PostMapping("/books/{id}/borrow")
    public Map<String,Object> borrowBook(@PathVariable String id, Authentication a) {
        User u = users.findByEmail(a.getName()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        Book b = books.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found"));
        if (b.getAvailableCopies() < 1) throw new ResponseStatusException(HttpStatus.CONFLICT, "No copies available");
        if (borrowRecords.existsByBookIdAndUserIdAndStatus(id, u.getId(), "ISSUED"))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You already have this book");
        List<BorrowRecord> active = borrowRecords.findByUserIdAndStatus(u.getId(), "ISSUED");
        if (active.size() >= 3) throw new ResponseStatusException(HttpStatus.CONFLICT, "Maximum 3 active books allowed");
        BorrowRecord br = new BorrowRecord();
        br.setBookId(id); br.setBookTitle(b.getTitle()); br.setUserId(u.getId()); br.setUserName(u.getName());
        br.setIssueDate(LocalDate.now()); br.setDueDate(LocalDate.now().plusDays(14)); br.setStatus("ISSUED");
        borrowRecords.save(br);
        b.setAvailableCopies(b.getAvailableCopies() - 1); books.save(b);
        return Map.of("message", "Book borrowed successfully", "dueDate", br.getDueDate());
    }

    @PostMapping("/books/{id}/wishlist")
    public Map<String,Object> toggleWishlist(@PathVariable String id, Authentication a) {
        User u = users.findByEmail(a.getName()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        if (wishlists.existsByUserIdAndBookId(u.getId(), id)) {
            wishlists.deleteByUserIdAndBookId(u.getId(), id);
            return Map.of("message", "Removed from wishlist");
        }
        Wishlist w = new Wishlist(); w.setUserId(u.getId()); w.setBookId(id);
        wishlists.save(w);
        return Map.of("message", "Added to wishlist");
    }

    @GetMapping("/wishlist")
    public List<Wishlist> getWishlist(Authentication a) {
        User u = users.findByEmail(a.getName()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        return wishlists.findByUserId(u.getId());
    }

    @PostMapping("/books/{id}/review")
    public Map<String,Object> addReview(@PathVariable String id, @RequestBody Map<String,Object> body, Authentication a) {
        User u = users.findByEmail(a.getName()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        Book b = books.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found"));
        if (reviews.existsByBookIdAndUserId(id, u.getId()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You already reviewed this book");
        int rating = Integer.parseInt(body.getOrDefault("rating", "0").toString());
        if (rating < 1 || rating > 5) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Rating must be 1-5");
        Review rev = new Review(); rev.setBookId(id); rev.setUserId(u.getId()); rev.setRating(rating);
        rev.setComment(body.getOrDefault("comment", "").toString()); reviews.save(rev);
        return Map.of("message", "Review added");
    }

    @GetMapping("/books/{id}/reviews")
    public List<Review> getReviews(@PathVariable String id) {
        return reviews.findByBookId(id);
    }

    @DeleteMapping("/reviews/{id}")
    public Map<String,Object> deleteReview(@PathVariable String id, Authentication a) {
        User u = users.findByEmail(a.getName()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        Review rev = reviews.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Review not found"));
        if (!rev.getUserId().equals(u.getId())) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not your review");
        reviews.deleteByIdAndUserId(id, u.getId());
        return Map.of("message", "Review deleted");
    }

    @PostMapping("/books/{id}/reading-progress")
    public Map<String,Object> updateProgress(@PathVariable String id, @RequestBody Map<String,Object> body, Authentication a) {
        User u = users.findByEmail(a.getName()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        Book b = books.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found"));
        int page = Integer.parseInt(body.getOrDefault("currentPage", "0").toString());
        boolean completed = Boolean.parseBoolean(body.getOrDefault("completed", "false").toString());
        ReadingProgress rp = new ReadingProgress();
        rp.setBookId(id); rp.setUserId(u.getId()); rp.setCurrentPage(page); rp.setCompleted(completed);
        readingProgress.save(rp);
        int pct = b.getPages() != null && b.getPages() > 0 ? page * 100 / b.getPages() : 0;
        return Map.of("message", "Progress updated", "percentage", Math.min(pct, 100));
    }

    @GetMapping("/books/{id}/reading-progress")
    public ReadingProgress getProgress(@PathVariable String id, Authentication a) {
        User u = users.findByEmail(a.getName()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        List<ReadingProgress> all = readingProgress.findAll();
        return all.stream().filter(x -> x.getBookId().equals(id) && x.getUserId().equals(u.getId())).findFirst().orElse(null);
    }
}