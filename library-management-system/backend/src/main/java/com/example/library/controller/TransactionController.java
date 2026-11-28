package com.example.library.controller;
import com.example.library.model.Transaction;
import com.example.library.repo.*;
import com.example.library.service.LibraryService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
@RestController @RequestMapping("/api/transactions")
public class TransactionController {
 private final LibraryService service; private final UserRepository users; private final StudentRepository students; private final TransactionRepository txs;
 public TransactionController(LibraryService s,UserRepository u,StudentRepository st,TransactionRepository t){service=s;users=u;students=st;txs=t;}
 record IssueRequest(String bookId,String studentId){}
 @PostMapping("/issue") public Transaction issue(@RequestBody IssueRequest r){return service.issue(r.bookId(),r.studentId());}
 @PostMapping("/{id}/return") public Transaction giveBack(@PathVariable String id){return service.returnBook(id);}
 @GetMapping public List<Transaction> all(){return service.all();}
 @GetMapping("/my") public List<Transaction> mine(org.springframework.security.core.Authentication a){
  var u=users.findByEmail(a.getName())
    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
  var s=students.findByEmail(u.getEmail())
    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student profile not found"));
  return txs.findByStudentId(s.getId());
 }
}
