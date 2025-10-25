package com.example.ecommerce.models;

import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete; // Import
import org.hibernate.annotations.Where; // Import

@Entity
@SQLDelete(sql = "UPDATE customer SET is_deleted = true WHERE id = ?") // Intercepts delete
@Where(clause = "is_deleted = false") // Filters all finds
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    @Column(unique = true)
    private String facebookName;

    @Column(nullable = false, unique = true)
    private String telephone;

    @Column(unique = true)
    private String telegram;

    private String address;

    @Column(nullable = false)
    private boolean isDeleted = false;

    public Customer() {
    }

    // Getters and Setters...
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getFacebookName() { return facebookName; }
    public void setFacebookName(String facebookName) { this.facebookName = facebookName; }
    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public String getTelegram() { return telegram; }
    public void setTelegram(String telegram) { this.telegram = telegram; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public boolean isDeleted() { return isDeleted; }
    public void setDeleted(boolean deleted) { isDeleted = deleted; }
}