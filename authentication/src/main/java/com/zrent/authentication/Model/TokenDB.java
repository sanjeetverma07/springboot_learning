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
@Document(collection = "tokens")
public class TokenDB {
    private String id;
    private String userId;
    private String token;
    private String createdAt;
    private String expiresAt;
    @Builder.Default
    private boolean isUsed = false;
}
