package com.example.library.controller;
import com.example.library.model.*;
import com.example.library.repo.StudentRepository;
import com.example.library.repo.UserRepository;
import com.example.library.security.JwtService;
import jakarta.validation.constraints.*;
import org.springframework.http.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.Map;

@RestController @RequestMapping("/api/auth")
public class AuthController {
 private final UserRepository users; private final StudentRepository students; private final PasswordEncoder encoder; private final AuthenticationManager auth; private final JwtService jwt;
 public AuthController(UserRepository u,StudentRepository st,PasswordEncoder e,AuthenticationManager a,JwtService j){users=u;students=st;encoder=e;auth=a;jwt=j;}
 record RegisterRequest(@NotBlank String name,@Email String email,@Size(min=8) String password){}
 record LoginRequest(@Email String email,@NotBlank String password){}
 @PostMapping("/register") public ResponseEntity<?> register(@RequestBody RegisterRequest r){
  if(users.findByEmail(r.email()).isPresent())return ResponseEntity.status(409).body(Map.of("message","Email already registered"));
  User u=new User(r.name(),r.email().toLowerCase(),encoder.encode(r.password()),Role.STUDENT);users.save(u);
  Student s=new Student();s.setName(r.name());s.setEmail(r.email().toLowerCase());s.setUserId(u.getId());students.save(s);
  return ResponseEntity.status(201).body(Map.of("message","Registration successful. You can now log in."));
 }
 @PostMapping("/login") public Map<String,Object> login(@RequestBody LoginRequest r){
  auth.authenticate(new UsernamePasswordAuthenticationToken(r.email().toLowerCase(),r.password()));
  User u=users.findByEmail(r.email().toLowerCase())
    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
  return Map.of("token",jwt.generate(u.getEmail()),"user",Map.of("id",u.getId(),"name",u.getName(),"email",u.getEmail(),"role",u.getRole().name()));
 }
 @GetMapping("/me") public Map<String,Object> me(org.springframework.security.core.Authentication a){
  User u=users.findByEmail(a.getName())
    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
  return Map.of("id",u.getId(),"name",u.getName(),"email",u.getEmail(),"role",u.getRole().name());
 }
}
