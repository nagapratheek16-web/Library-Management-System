package com.example.library.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("reading_progress")
public class ReadingProgress {
    @Id private String id;
    @Indexed private String bookId;
    @Indexed private String userId;
    private int currentPage;
    private boolean completed;
    public ReadingProgress() {}
    public String getId(){return id;} public void setId(String v){id=v;}
    public String getBookId(){return bookId;} public void setBookId(String v){bookId=v;}
    public String getUserId(){return userId;} public void setUserId(String v){userId=v;}
    public int getCurrentPage(){return currentPage;} public void setCurrentPage(int v){currentPage=v;}
    public boolean isCompleted(){return completed;} public void setCompleted(boolean v){completed=v;}
}