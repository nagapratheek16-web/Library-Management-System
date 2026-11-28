package com.example.library.controller;
import com.example.library.model.Student;
import com.example.library.repo.StudentRepository;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
@RestController @RequestMapping("/api/students")
public class StudentController {
 private final StudentRepository repo; public StudentController(StudentRepository r){repo=r;}
 @GetMapping public List<Student> all(){return repo.findAll();}
 @PostMapping public Student create(@Valid @RequestBody Student s){return repo.save(s);}
 @PutMapping("/{id}") public Student update(@PathVariable String id,@Valid @RequestBody Student s){
  Student old=repo.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
  old.setName(s.getName());old.setEmail(s.getEmail());old.setPhone(s.getPhone());old.setDepartment(s.getDepartment());return repo.save(old);
 }
 @DeleteMapping("/{id}") public void delete(@PathVariable String id){repo.deleteById(id);}
}
