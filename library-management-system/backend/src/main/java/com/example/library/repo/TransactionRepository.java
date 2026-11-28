package com.example.library.repo;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;
import com.example.library.model.Transaction;
public interface TransactionRepository extends MongoRepository<Transaction,String> {
 List<Transaction> findByStudentId(String studentId);
 List<Transaction> findByStudentIdAndStatus(String studentId,String status);
 boolean existsByBookIdAndStudentIdAndStatus(String bookId,String studentId,String status);
 long countByStatus(String status);
}
