package com.example.library.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("wishlists")
public class Wishlist {
    @Id private String id;
    @Indexed private String userId;
    @Indexed private String bookId;
    public Wishlist() {}
    public String getId(){return id;} public void setId(String v){id=v;}
    public String getUserId(){return userId;} public void setUserId(String v){userId=v;}
    public String getBookId(){return bookId;} public void setBookId(String v){bookId=v;}
}