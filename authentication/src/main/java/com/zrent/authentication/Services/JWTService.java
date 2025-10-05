package com.zrent.authentication.Services;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import com.zrent.authentication.Configuration.CustomError;
import com.zrent.authentication.Configuration.EncoderDecoder;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

@Service
public class JWTService {
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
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

    public Map<String, Object> decodeJWT(String token) {
        try {
            Map<String, Object> data = new HashMap<>();
            @SuppressWarnings("deprecation")
            Claims claim = Jwts.parser()
                    .setSigningKey(SECRET_KEY)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
            data.put("email", claim.getSubject());
            data.put("issuedAt", claim.getIssuedAt());
            data.put("expiration", claim.getExpiration());
            return data;
        } catch (Exception e) {
            // throw new CustomError("Not Authenticated",401);
            throw new CustomError(e.getMessage(), 401);
        }
    }
    @Autowired
    private EncoderDecoder encoderDecoder;
    public boolean verifyToken(String token) {
            Map<String, Object> data = decodeJWT(token);
        String key = encoderDecoder.encode(String.valueOf(data.get("email")) + String.valueOf(data.get("issuedAt")));
        boolean isTokenRevoked = (String)redisTemplate.opsForValue()
                .get(key) == null;
        Date expirationDate = (Date) data.get("expiration");
        if (expirationDate != null && expirationDate.after(new Date()) && !((String) data.get("email")).isEmpty()
                && isTokenRevoked) {
            return true;
        } else
            return false;
        }
}
