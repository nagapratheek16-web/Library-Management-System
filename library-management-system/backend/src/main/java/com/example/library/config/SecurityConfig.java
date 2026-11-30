package com.example.library.config;
import com.example.library.security.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.*;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.*;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.*;
import java.util.List;
@Configuration
public class SecurityConfig {
 @Bean PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder();}
 @Bean AuthenticationManager authenticationManager(AuthenticationConfiguration c)throws Exception{return c.getAuthenticationManager();}
 @Bean SecurityFilterChain filterChain(HttpSecurity http,JwtFilter jwt)throws Exception{
  return http.csrf(c->c.disable()).cors(c->{}).sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
   .authorizeHttpRequests(a->a.requestMatchers("/api/auth/**").permitAll().requestMatchers(HttpMethod.GET,"/api/books/**").permitAll()
    .requestMatchers(HttpMethod.POST,"/api/books/{id}/borrow").authenticated()
    .requestMatchers(HttpMethod.POST,"/api/books/{id}/wishlist").authenticated()
    .requestMatchers(HttpMethod.GET,"/api/wishlist").authenticated()
    .requestMatchers(HttpMethod.POST,"/api/books/{id}/review").authenticated()
    .requestMatchers(HttpMethod.GET,"/api/books/{id}/reviews").permitAll()
    .requestMatchers(HttpMethod.DELETE,"/api/reviews/{id}").authenticated()
    .requestMatchers(HttpMethod.POST,"/api/books/{id}/reading-progress").authenticated()
    .requestMatchers(HttpMethod.GET,"/api/books/{id}/reading-progress").authenticated()
    .requestMatchers("/api/transactions/my").hasRole("STUDENT")
    .requestMatchers("/api/**").hasAnyRole("ADMIN","LIBRARIAN").anyRequest().authenticated())
   .addFilterBefore(jwt,UsernamePasswordAuthenticationFilter.class).build();
 }
 @Bean CorsConfigurationSource corsConfigurationSource(@Value("${app.cors.origin}") String origin){
  CorsConfiguration c=new CorsConfiguration();c.setAllowedOrigins(List.of(origin));c.setAllowedMethods(List.of("GET","POST","PUT","DELETE","OPTIONS"));c.setAllowedHeaders(List.of("Authorization","Content-Type"));
  UrlBasedCorsConfigurationSource s=new UrlBasedCorsConfigurationSource();s.registerCorsConfiguration("/**",c);return s;
 }
}
