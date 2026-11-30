package com.example.library.model;

import java.time.LocalDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("borrow_records")
public class BorrowRecord {
    @Id private String id;
    @Indexed private String bookId;
    private String bookTitle;
    @Indexed private String userId;
    private String userName;
    private LocalDate issueDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private String status;
    public BorrowRecord() {}
    public String getId(){return id;} public void setId(String v){id=v;}
    public String getBookId(){return bookId;} public void setBookId(String v){bookId=v;}
    public String getBookTitle(){return bookTitle;} public void setBookTitle(String v){bookTitle=v;}
    public String getUserId(){return userId;} public void setUserId(String v){userId=v;}
    public String getUserName(){return userName;} public void setUserName(String v){userName=v;}
    public LocalDate getIssueDate(){return issueDate;} public void setIssueDate(LocalDate v){issueDate=v;}
    public LocalDate getDueDate(){return dueDate;} public void setDueDate(LocalDate v){dueDate=v;}
    public LocalDate getReturnDate(){return returnDate;} public void setReturnDate(LocalDate v){returnDate=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
}