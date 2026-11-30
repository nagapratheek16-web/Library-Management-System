package com.example.library.repo;

import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;
import com.example.library.model.Wishlist;

public interface WishlistRepository extends MongoRepository<Wishlist,String> {
    List<Wishlist> findByUserId(String userId);
    boolean existsByUserIdAndBookId(String userId, String bookId);
    void deleteByUserIdAndBookId(String userId, String bookId);
}