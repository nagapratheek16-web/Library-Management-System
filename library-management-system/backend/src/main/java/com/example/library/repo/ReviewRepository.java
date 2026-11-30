package com.example.library.repo;

import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;
import com.example.library.model.Review;

public interface ReviewRepository extends MongoRepository<Review,String> {
    List<Review> findByBookId(String bookId);
    boolean existsByBookIdAndUserId(String bookId, String userId);
    void deleteByIdAndUserId(String id, String userId);
}