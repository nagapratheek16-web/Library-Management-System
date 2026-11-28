package com.example.library.repo;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;
import com.example.library.model.Book;
public interface BookRepository extends MongoRepository<Book,String> {
 List<Book> findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(String title,String author);
}
