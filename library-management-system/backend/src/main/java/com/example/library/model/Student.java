package com.example.library.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import jakarta.validation.constraints.*;

@Document("students")
public class Student {
    @Id private String id;
    @NotBlank private String name;
    @Indexed(unique=true) @NotBlank private String email;
    private String phone;
    private String department;
    private String userId;
    public Student() {}
    public String getId(){return id;} public void setId(String v){id=v;}
    public String getName(){return name;} public void setName(String v){name=v;}
    public String getEmail(){return email;} public void setEmail(String v){email=v;}
    public String getPhone(){return phone;} public void setPhone(String v){phone=v;}
    public String getDepartment(){return department;} public void setDepartment(String v){department=v;}
    public String getUserId(){return userId;} public void setUserId(String v){userId=v;}
}
