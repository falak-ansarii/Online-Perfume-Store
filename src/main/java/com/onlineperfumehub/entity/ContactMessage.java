package com.onlineperfumehub.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "contact_messages")
public class ContactMessage {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name="customer_name", nullable=false, length=120) private String name;
    @Column(nullable=false, length=190) private String email;
    @Column(nullable=false, length=100) private String subject;
    @Column(nullable=false, columnDefinition="TEXT") private String message;
    @Column(nullable=false, length=20) private String status = "NEW";
    @Column(name="created_at", nullable=false, updatable=false) private LocalDateTime createdAt;
    @PrePersist public void beforeSave(){ if(createdAt==null) createdAt=LocalDateTime.now(); if(status==null) status="NEW"; }
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public String getName(){return name;} public void setName(String v){name=v;}
    public String getEmail(){return email;} public void setEmail(String v){email=v;}
    public String getSubject(){return subject;} public void setSubject(String v){subject=v;}
    public String getMessage(){return message;} public void setMessage(String v){message=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime v){createdAt=v;}
}
