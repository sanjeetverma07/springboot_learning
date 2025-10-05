package com.zrent.authentication.Services.PasswordReset;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.zrent.authentication.Model.TokenDB;
import com.zrent.authentication.Model.User;
import com.zrent.authentication.Services.JWTService;
import com.zrent.authentication.repository.TokenDBRepository;
import com.zrent.authentication.repository.UserRepository;

@Service
public class PasswordReset {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private TokenDBRepository tokenDBRepository;
    @Autowired
    private JWTService jwtService;
    @Autowired
    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    public ResponseEntity<?> forgotPassword(String email) {
        User user = userRepository.findByEmail(email);
        if (user != null) {
            TokenDB newToken = TokenDB.builder()
                    .userId(user.getId())
                    .createdAt(String.valueOf(System.currentTimeMillis()))
                    .expiresAt(String.valueOf(System.currentTimeMillis() + 60 * 60 * 1000))
                    .token(passwordEncoder.encode(user.getId() + user.getEmail() + System.currentTimeMillis()))
                    .isUsed(false)
                    .build();
            tokenDBRepository.save(newToken);
        }
        return ResponseEntity.ok(null);
    }
    // User newUser= User.builder()
    //                 .email(registerData.getEmail())
    //                 .password(passwordEncoder.encode(registerData.getPassword()))
    //                 .build();
    //         User userId = userRepository.save(newUser);
    public ResponseEntity<?> changePassword(String newPassword, String token) {
        if(!jwtService.verifyToken(token)) {
            return ResponseEntity.status(401).body("Invalid token");
        }
        return ResponseEntity.ok("Password changed successfully");
    }
}