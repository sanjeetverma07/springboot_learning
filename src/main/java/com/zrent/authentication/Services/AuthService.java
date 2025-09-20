package com.zrent.authentication.Services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.zrent.authentication.DTO.LoginDTO;
import com.zrent.authentication.DTO.UserDTO;
import com.zrent.authentication.Model.User;
import com.zrent.authentication.repository.UserRepository;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class AuthService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuthenticationProvider authenticationProvider;

    @Autowired
    private JWTService jwtService;

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public ResponseEntity<?> getUsers() {
        try {
            List<User> users = userRepository.findAll();
            List<UserDTO> result = users.stream().map(user-> new UserDTO(user.getId(), user.getEmail(), user.getMobile(), user.getRoles())).collect(Collectors.toList());
            return ResponseEntity.status(HttpStatusCode.valueOf(200)).body(result);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatusCode.valueOf(500)).body("Error retrieving users");
        }
    }

    public ResponseEntity<?> login(LoginDTO loginData) {
        try {
            if (loginData.getEmail() == null || loginData.getPassword() == null ||
                    loginData.getEmail().isEmpty() || loginData.getPassword().isEmpty()) {
                return ResponseEntity.status(HttpStatusCode.valueOf(400)).body("Email and Password are required");
            }
            // User user = userRepository.findByEmail(loginData.getEmail());
            // if (user == null || !passwordEncoder.matches(loginData.getPassword(), user.getPassword())) {
            //     return ResponseEntity.status(HttpStatusCode.valueOf(401)).body("Invalid email or password");
            // }
            try {
                Authentication authorized= authenticationProvider.authenticate(new UsernamePasswordAuthenticationToken(loginData.getEmail(), loginData.getPassword()));
                if(authorized==null || !authorized.isAuthenticated()) {
                    return ResponseEntity.status(HttpStatusCode.valueOf(401)).body("Authentication failed");
                }else{
                    String token= jwtService.generateToken(loginData.getEmail());

                    return ResponseEntity.status(HttpStatusCode.valueOf(200)).body(token);
                }
            } catch (Exception e) {
                return ResponseEntity.status(HttpStatusCode.valueOf(401)).body("Authentication failed");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatusCode.valueOf(500)).body("Something went wrong during login");
        }
    }

    public ResponseEntity<?> register(User registerData) {
        try {
            if (registerData.getEmail() == null || registerData.getPassword() == null ||
                    registerData.getEmail().isEmpty() || registerData.getPassword().isEmpty()) {
                return ResponseEntity.status(HttpStatusCode.valueOf(400)).body("Email and Password are required");
            }
            final String EMAIL_PATTERN ="^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9-]+\\.[a-zA-Z]{2,}$";
            if(!Pattern.matches(EMAIL_PATTERN, registerData.getEmail())) {
                return ResponseEntity.status(HttpStatusCode.valueOf(400)).body("Invalid email format");
            }
            if(userRepository.findByEmail(registerData.getEmail().toLowerCase()) != null) {
                return ResponseEntity.status(HttpStatusCode.valueOf(400)).body("Email already in use");
            }
            final String PASSWORD_PATTERN ="^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,20}$";
            if(!Pattern.matches(PASSWORD_PATTERN, registerData.getPassword())) {
                return ResponseEntity.status(HttpStatusCode.valueOf(400)).body("Your password is too weak");
            }
            registerData.setEmail(registerData.getEmail().toLowerCase());
            registerData.setPassword(passwordEncoder.encode(registerData.getPassword()));
            registerData.setRoles("USER");
            userRepository.save(registerData);
            return ResponseEntity.status(HttpStatusCode.valueOf(201)).body("User registered successfully");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatusCode.valueOf(500)).body("Error during registration: ");
        }
    }

    public ResponseEntity<?> verifyToken(String token) {
        return ResponseEntity.status(HttpStatusCode.valueOf(200)).body(jwtService.verifyToken(token)); 
    }

}