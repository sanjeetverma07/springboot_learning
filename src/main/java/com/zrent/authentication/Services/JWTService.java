package com.zrent.authentication.Services;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

@Service
public class JWTService {
    private SecretKey SECRET_KEY;
    public JWTService(@Value("${SECRET_KEY}") String secret) {
        this.SECRET_KEY = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }
    @SuppressWarnings("deprecation")
    public String generateToken(String username) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("email", username);
        return Jwts.builder()
            .claims(claims)
            .subject(username)
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 10)) // 10 hours
            .signWith(SignatureAlgorithm.HS256, SECRET_KEY)
            .compact();
    }
    public ResponseEntity<?> verifyToken(String token){
        HashMap<String, String> res = new HashMap<>();
        res.put("isValid", "false");
        try{
            @SuppressWarnings("deprecation")
            Claims claims = Jwts.parser()
                        .setSigningKey(SECRET_KEY)
                        .build()
                        .parseClaimsJws(token)
                        .getBody();
            if(claims != null){
                res.put("isValid", "true");
                res.put("Email", (String) claims.get("email"));
                return ResponseEntity.status(HttpStatusCode.valueOf(200)).body(res);
            }else 
            return ResponseEntity.status(HttpStatusCode.valueOf(401)).body(res);
        }catch(Exception e){
            return ResponseEntity.status(HttpStatusCode.valueOf(403)).body(res);
        }
    }
}
