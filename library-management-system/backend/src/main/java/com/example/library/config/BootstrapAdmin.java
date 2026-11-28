package com.example.library.config;
import com.example.library.model.*;
import com.example.library.repo.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
@Configuration
public class BootstrapAdmin {
 @Bean CommandLineRunner bootstrap(UserRepository users,PasswordEncoder encoder,
  @Value("${app.bootstrap.admin:false}") boolean enabled,
  @Value("${app.bootstrap.email:}") String email,
  @Value("${app.bootstrap.password:}") String password){
  return args->{if(enabled && !email.isBlank() && password.length()>=12 && users.findByEmail(email.toLowerCase()).isEmpty())
   users.save(new User("System Administrator",email.toLowerCase(),encoder.encode(password),Role.ADMIN));};
 }
}
