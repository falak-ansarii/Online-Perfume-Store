package com.onlineperfumehub.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "custom_hamper_requests")
public class CustomHamperRequest {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name="customer_name", nullable=false, length=120) private String name;
    @Column(nullable=false, length=190) private String email;
    @Column(name="notification_email", length=190) private String notificationEmail;
    @Column(nullable=false, length=40) private String phone;
    @Column(length=40) private String budget;
    @Column(length=60) private String occasion;
    @Column(length=60) private String mood;
    @Column(length=100) private String perfume;
    @Column(length=100) private String chocolate;
    @Column(length=100) private String flowers;
    @Column(name="extra_gift", length=100) private String extraGift;
    @Column(columnDefinition="TEXT") private String message;
    @Column(nullable=false, length=20) private String status = "PENDING";
    @Column(name="created_at", nullable=false, updatable=false) private LocalDateTime createdAt;
    @PrePersist public void beforeSave() { if (createdAt == null) createdAt = LocalDateTime.now(); if (status == null) status = "PENDING"; }
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public String getName(){return name;} public void setName(String v){name=v;}
    public String getEmail(){return email;} public void setEmail(String v){email=v;}
    public String getNotificationEmail(){return notificationEmail;} public void setNotificationEmail(String v){notificationEmail=v;}
    public String getPhone(){return phone;} public void setPhone(String v){phone=v;}
    public String getBudget(){return budget;} public void setBudget(String v){budget=v;}
    public String getOccasion(){return occasion;} public void setOccasion(String v){occasion=v;}
    public String getMood(){return mood;} public void setMood(String v){mood=v;}
    public String getPerfume(){return perfume;} public void setPerfume(String v){perfume=v;}
    public String getChocolate(){return chocolate;} public void setChocolate(String v){chocolate=v;}
    public String getFlowers(){return flowers;} public void setFlowers(String v){flowers=v;}
    public String getExtraGift(){return extraGift;} public void setExtraGift(String v){extraGift=v;}
    public String getMessage(){return message;} public void setMessage(String v){message=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime v){createdAt=v;}
}
