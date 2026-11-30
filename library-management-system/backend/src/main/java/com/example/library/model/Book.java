package com.example.library.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import jakarta.validation.constraints.*;

@Document("books")
public class Book {
    @Id private String id;
    @NotBlank private String title;
    @NotBlank private String author;
    @Indexed private String isbn;
    private String category;
    private String publisher;
    private Integer publicationYear;
    private String description;
    private Integer pages;
    private String language;
    @Min(0) private int totalCopies;
    @Min(0) private int availableCopies;
    public Book() {}
    public String getId(){return id;} public void setId(String v){id=v;}
    public String getTitle(){return title;} public void setTitle(String v){title=v;}
    public String getAuthor(){return author;} public void setAuthor(String v){author=v;}
    public String getIsbn(){return isbn;} public void setIsbn(String v){isbn=v;}
    public String getCategory(){return category;} public void setCategory(String v){category=v;}
    public String getPublisher(){return publisher;} public void setPublisher(String v){publisher=v;}
    public Integer getPublicationYear(){return publicationYear;} public void setPublicationYear(Integer v){publicationYear=v;}
    public String getDescription(){return description;} public void setDescription(String v){description=v;}
    public Integer getPages(){return pages;} public void setPages(Integer v){pages=v;}
    public String getLanguage(){return language;} public void setLanguage(String v){language=v;}
    public int getTotalCopies(){return totalCopies;} public void setTotalCopies(int v){totalCopies=v;}
    public int getAvailableCopies(){return availableCopies;} public void setAvailableCopies(int v){availableCopies=v;}
}
