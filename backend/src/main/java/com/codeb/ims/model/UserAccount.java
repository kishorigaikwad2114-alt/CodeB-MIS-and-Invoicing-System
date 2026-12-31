package com.codeb.ims.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="users")
public class UserAccount {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long userId;
 @Column(nullable=false,length=100) private String fullName;
 @Column(nullable=false,unique=true,length=100) private String email;
 @Column(nullable=false) private String passwordHash;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=30) private Role role=Role.SALES_PERSON;
 @Column(nullable=false) private boolean active=true;
 private LocalDateTime createdAt=LocalDateTime.now();
 public Long getUserId(){return userId;} public String getFullName(){return fullName;} public void setFullName(String v){fullName=v;}
 public String getEmail(){return email;} public void setEmail(String v){email=v.toLowerCase().trim();}
 public String getPasswordHash(){return passwordHash;} public void setPasswordHash(String v){passwordHash=v;}
 public Role getRole(){return role;} public void setRole(Role v){role=v;} public boolean isActive(){return active;} public void setActive(boolean v){active=v;}
 public LocalDateTime getCreatedAt(){return createdAt;}
}
