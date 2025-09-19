package com.example.ecommerce.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class CustomerDto {
    private int id;
    @NotBlank @Size(max = 50) private String firstName;
    @NotBlank @Size(max = 50) private String lastName;
    @Size(max = 100) private String facebookName;
    @NotBlank @Size(max = 15) @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$") private String telephone;
    @Size(max = 100) @Pattern(regexp = "^(@[A-Za-z0-9_]{5,})?$") private String telegram;
    @Size(max = 255) private String address;
    private String error;

    public CustomerDto() {
    }

    public CustomerDto(String error) {
        this.id = 0;
        this.error = error;
    }

    public CustomerDto(int id, String firstName, String lastName, String facebookName, String telephone, String telegram, String address) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.facebookName = facebookName;
        this.telephone = telephone;
        this.telegram = telegram;
        this.address = address;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getFacebookName() {
        return facebookName;
    }

    public void setFacebookName(String facebookName) {
        this.facebookName = facebookName;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getTelegram() {
        return telegram;
    }

    public void setTelegram(String telegram) {
        this.telegram = telegram;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}
