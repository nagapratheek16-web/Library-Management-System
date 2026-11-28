package com.example.library.repo;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;
import com.example.library.model.Student;
public interface StudentRepository extends MongoRepository<Student,String> { Optional<Student> findByEmail(String email); }
