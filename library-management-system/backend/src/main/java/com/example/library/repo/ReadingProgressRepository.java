package com.example.library.repo;

import org.springframework.data.mongodb.repository.MongoRepository;
import com.example.library.model.ReadingProgress;

public interface ReadingProgressRepository extends MongoRepository<ReadingProgress,String> {
    boolean existsByBookIdAndUserId(String bookId, String userId);
    void deleteByBookIdAndUserId(String bookId, String userId);
}