package com.example.library.repo;

import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;
import com.example.library.model.BorrowRecord;

public interface BorrowRecordRepository extends MongoRepository<BorrowRecord,String> {
    List<BorrowRecord> findByUserIdAndStatus(String userId, String status);
    boolean existsByBookIdAndUserIdAndStatus(String bookId, String userId, String status);
}