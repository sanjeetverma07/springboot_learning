package com.zrent.authentication.DTO;

import org.springframework.data.annotation.Id;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class UserDTO {
    @Id
    private String id;
    private String email;
    private String mobile;
    private String role;
}
