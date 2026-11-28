package com.example.library.service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.example.library.model.*;
import com.example.library.repo.*;

@Service
public class LibraryService {
 private final BookRepository books; private final StudentRepository students; private final TransactionRepository txs;
 public LibraryService(BookRepository b,StudentRepository s,TransactionRepository t){books=b;students=s;txs=t;}

 public Transaction issue(String bookId,String studentId){
  Book b=books.findById(bookId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Book not found"));
  Student s=students.findById(studentId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Student not found"));
  if(b.getAvailableCopies()<1)throw new ResponseStatusException(HttpStatus.CONFLICT,"No copies available");
  if(txs.existsByBookIdAndStudentIdAndStatus(bookId,studentId,"ISSUED"))throw new ResponseStatusException(HttpStatus.CONFLICT,"This student already has this book");
  if(txs.findByStudentIdAndStatus(studentId,"ISSUED").size()>=3)throw new ResponseStatusException(HttpStatus.CONFLICT,"A student can have at most 3 active books");
  b.setAvailableCopies(b.getAvailableCopies()-1);books.save(b);
  Transaction t=new Transaction();t.setBookId(bookId);t.setBookTitle(b.getTitle());t.setStudentId(studentId);t.setStudentName(s.getName());
  t.setIssueDate(LocalDate.now());t.setDueDate(LocalDate.now().plusDays(14));t.setStatus("ISSUED");t.setFine(0);return txs.save(t);
 }
 public Transaction returnBook(String id){
  Transaction t=txs.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Transaction not found"));
  if(!"ISSUED".equals(t.getStatus()))throw new ResponseStatusException(HttpStatus.CONFLICT,"Book has already been returned");
  LocalDate today=LocalDate.now();long late=Math.max(0,ChronoUnit.DAYS.between(t.getDueDate(),today));
  t.setReturnDate(today);t.setFine(late*5.0);t.setStatus("RETURNED");
  Book b=books.findById(t.getBookId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Book record not found"));
  b.setAvailableCopies(Math.min(b.getTotalCopies(),b.getAvailableCopies()+1));books.save(b);return txs.save(t);
 }
 public List<Transaction> all(){return txs.findAll();}
 public List<Transaction> mine(String email,UserRepository users,StudentRepository students){
  User u=users.findByEmail(email).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
  Student s=students.findByEmail(u.getEmail()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Student profile not found"));
  return txs.findByStudentId(s.getId());
 }
}
