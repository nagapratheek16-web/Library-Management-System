package com.example.library.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("reviews")
public class Review {
    @Id private String id;
    @Indexed private String bookId;
    @Indexed private String userId;
    private int rating;
    private String comment;
    public Review() {}
    public String getId(){return id;} public void setId(String v){id=v;}
    public String getBookId(){return bookId;} public void setBookId(String v){bookId=v;}
    public String getUserId(){return userId;} public void setUserId(String v){userId=v;}
    public int getRating(){return rating;} public void setRating(int v){rating=v;}
    public String getComment(){return comment;} public void setComment(String v){comment=v;}
}