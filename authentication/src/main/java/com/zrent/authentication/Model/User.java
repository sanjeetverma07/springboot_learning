package com.zrent.authentication.Model;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Builder;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
@Document(collection = "users")
public class User {
    @Id
    private String id;
    private String email;
    private String password;
    @Builder.Default
    private boolean isVerified = false;
    @Builder.Default
    private String roles = "USER";
}
