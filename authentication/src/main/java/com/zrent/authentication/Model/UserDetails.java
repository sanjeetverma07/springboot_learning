package com.zrent.authentication.Model;

import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
@Document(collection = "userDetails")
public class UserDetails {
    private String id;
    private String userId;
    private String firstName;
    private String lastName;
    private String email;
    private String mobile;
    private String address;
    private String zipCode;
    private String country;
    private String dob;
    private String gender;
    private String profileImageUrl;
    private String createdAt;
}
