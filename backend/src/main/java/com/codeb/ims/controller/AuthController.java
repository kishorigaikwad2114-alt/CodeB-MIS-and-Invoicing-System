package com.codeb.ims.controller;
import com.codeb.ims.dto.*;import com.codeb.ims.model.*;import com.codeb.ims.repository.UserRepository;import com.codeb.ims.security.JwtService;
import jakarta.validation.Valid;import org.springframework.http.*;import org.springframework.security.crypto.password.PasswordEncoder;import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController @RequestMapping("/api/auth")
public class AuthController {
 private final UserRepository users;private final PasswordEncoder encoder;private final JwtService jwt;
 public AuthController(UserRepository u,PasswordEncoder e,JwtService j){users=u;encoder=e;jwt=j;}
 @PostMapping("/register") public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest r){
  if(users.existsByEmail(r.getEmail().trim().toLowerCase()))return ResponseEntity.badRequest().body(Map.of("message","Email already registered"));
  UserAccount u=new UserAccount();u.setFullName(r.getFullName().trim());u.setEmail(r.getEmail());u.setPasswordHash(encoder.encode(r.getPassword()));u.setRole(Role.SALES_PERSON);users.save(u);
  return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message","Registration successful. Ask the system administrator to grant ADMIN access if required."));
 }
 @PostMapping("/login") public ResponseEntity<?> login(@Valid @RequestBody AuthRequest r){
  var u=users.findByEmail(r.getEmail().trim().toLowerCase()).orElse(null);
  if(u==null||!u.isActive()||!encoder.matches(r.getPassword(),u.getPasswordHash()))return ResponseEntity.status(401).body(Map.of("message","Invalid email or password"));
  return ResponseEntity.ok(Map.of("token",jwt.generate(u.getEmail(),u.getRole().name()),"email",u.getEmail(),"fullName",u.getFullName(),"role",u.getRole().name()));
 }
}
