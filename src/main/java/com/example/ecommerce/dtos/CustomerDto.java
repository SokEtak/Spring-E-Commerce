package com.example.ecommerce.dtos;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class CustomerDto {

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private int id;

    @NotBlank(message = "firstName cannot be blank")
    private String firstName;

    @NotBlank(message = "lastName cannot be blank")
    private String lastName;

    private String facebookName;

    @NotBlank(message = "telephone cannot be blank")
    private String telephone;

    private String telegram;

    private String address;

    // The 'isDeleted' field has been removed

    public CustomerDto() {
    }

    // Constructor updated to remove 'isDeleted'
    public CustomerDto(int id, String firstName, String lastName, String facebookName, String telephone, String telegram, String address) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.facebookName = facebookName;
        this.telephone = telephone;
        this.telegram = telegram;
        this.address = address;
        // 'this.isDeleted' assignment removed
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
}