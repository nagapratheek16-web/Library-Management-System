package com.example.library.model;

import java.time.LocalDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("transactions")
public class Transaction {
    @Id private String id;
    @Indexed private String bookId;
    private String bookTitle;
    @Indexed private String studentId;
    private String studentName;
    private LocalDate issueDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private double fine;
    private String status;
    public Transaction() {}
    public String getId(){return id;} public void setId(String v){id=v;}
    public String getBookId(){return bookId;} public void setBookId(String v){bookId=v;}
    public String getBookTitle(){return bookTitle;} public void setBookTitle(String v){bookTitle=v;}
    public String getStudentId(){return studentId;} public void setStudentId(String v){studentId=v;}
    public String getStudentName(){return studentName;} public void setStudentName(String v){studentName=v;}
    public LocalDate getIssueDate(){return issueDate;} public void setIssueDate(LocalDate v){issueDate=v;}
    public LocalDate getDueDate(){return dueDate;} public void setDueDate(LocalDate v){dueDate=v;}
    public LocalDate getReturnDate(){return returnDate;} public void setReturnDate(LocalDate v){returnDate=v;}
    public double getFine(){return fine;} public void setFine(double v){fine=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
}
