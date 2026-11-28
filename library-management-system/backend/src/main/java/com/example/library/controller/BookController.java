package com.example.library.controller;
import com.example.library.model.Book;
import com.example.library.repo.BookRepository;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
@RestController @RequestMapping("/api/books")
public class BookController {
 private final BookRepository repo; public BookController(BookRepository r){repo=r;}
 @GetMapping public List<Book> all(@RequestParam(required=false) String q){return q==null||q.isBlank()?repo.findAll():repo.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(q,q);}
 @PostMapping public Book create(@Valid @RequestBody Book b){b.setAvailableCopies(b.getTotalCopies());return repo.save(b);}
 @PutMapping("/{id}") public Book update(@PathVariable String id,@Valid @RequestBody Book b){
  Book old=repo.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
  int issued=old.getTotalCopies()-old.getAvailableCopies();
  if(b.getTotalCopies()<issued)throw new ResponseStatusException(HttpStatus.CONFLICT,"Total copies cannot be less than currently issued copies");
  old.setTitle(b.getTitle());old.setAuthor(b.getAuthor());old.setIsbn(b.getIsbn());old.setCategory(b.getCategory());old.setTotalCopies(b.getTotalCopies());old.setAvailableCopies(b.getTotalCopies()-issued);return repo.save(old);
 }
 @DeleteMapping("/{id}") public void delete(@PathVariable String id){repo.deleteById(id);}
}
