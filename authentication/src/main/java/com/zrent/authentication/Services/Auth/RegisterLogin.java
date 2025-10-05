package com.zrent.authentication.Services.Auth;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.zrent.authentication.Configuration.CustomError;
import com.zrent.authentication.DTO.LoginDTO;
import com.zrent.authentication.DTO.RegisterUserDTO;
import com.zrent.authentication.DTO.ResponseBody;
import com.zrent.authentication.Model.TokenDB;
import com.zrent.authentication.Model.User;
import com.zrent.authentication.Model.UserDetails;
import com.zrent.authentication.Services.JWTService;
import com.zrent.authentication.repository.UserRepository;
import com.zrent.authentication.repository.TokenDBRepository;
import com.zrent.authentication.repository.UserDetailsRepository;

import java.util.regex.Pattern;

class EmailPasswordVAlidator{
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9-]+\\.[a-zA-Z]{2,}$");
    private static final Pattern PASSWORD_PATTERN = Pattern.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,20}$");

    public boolean isValidEmail(String email) {
        return EMAIL_PATTERN.matcher(email).matches();
    }

    public boolean isValidPassword(String password) {
        return PASSWORD_PATTERN.matcher(password).matches();
    }
}

@Service
public class RegisterLogin {
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private UserDetailsRepository userDetailsRepository;
    @Autowired
    private TokenDBRepository tokenDBRepository;
    
    @Autowired
    private AuthenticationProvider authenticationProvider;
    
    @Autowired
    private JWTService jwtService;

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private EmailPasswordVAlidator validator = new EmailPasswordVAlidator();

    public ResponseEntity<?> login(LoginDTO loginData) {
        ResponseBody responseBody= new ResponseBody();
        try {
            responseBody.setStatus("400");
            if (loginData.getEmail() == null || loginData.getPassword() == null ||
                    loginData.getEmail().isEmpty() || loginData.getPassword().isEmpty()) {
                responseBody.setBody("Email and Password are required");
                return ResponseEntity.status(HttpStatusCode.valueOf(400)).body(responseBody);
            }
            try {
                Authentication authorized= authenticationProvider.authenticate(new UsernamePasswordAuthenticationToken(loginData.getEmail(), loginData.getPassword()));
                if(authorized==null || !authorized.isAuthenticated()) {
                    responseBody.setStatus("401");
                    responseBody.setBody("Authentication failed");
                    return ResponseEntity.status(HttpStatusCode.valueOf(401)).body(responseBody);
                }else{
                    String token= jwtService.generateToken(loginData.getEmail());
                    responseBody.setStatus("200");
                    responseBody.setBody(token);
                    return ResponseEntity.status(HttpStatusCode.valueOf(200)).body(responseBody);
                }
            } catch (Exception e) {
                throw new CustomError("Authentication failed",401);
            }
        } catch (Exception e) {
            throw new CustomError("Something went wrong during login",500);
        }
    }
    

    public ResponseEntity<?> register(RegisterUserDTO registerData) {
        try {
            ResponseBody responseBody= new ResponseBody();
            responseBody.setStatus("400");
            registerData.setEmail(registerData.getEmail().trim().toLowerCase());
            if(registerData.getEmail() == null || registerData.getEmail().isEmpty() || !validator.isValidEmail(registerData.getEmail())) {
                responseBody.setBody("Invalid Email format");
                return ResponseEntity.status(HttpStatusCode.valueOf(400)).body(responseBody);
            }else if(!validator.isValidPassword(registerData.getPassword())) {
                responseBody.setBody("Password must be 8-20 characters long, contain at least one uppercase letter, one lowercase letter, one digit, and one special character.");
                return ResponseEntity.status(HttpStatusCode.valueOf(400)).body(responseBody);
            }
            if(userRepository.findByEmail(registerData.getEmail()) != null) {
                responseBody.setBody("Email already in use");
                return ResponseEntity.status(HttpStatusCode.valueOf(400)).body(responseBody);
            }
            User newUser= User.builder()
                    .email(registerData.getEmail())
                    .password(passwordEncoder.encode(registerData.getPassword()))
                    .build();
            User userId = userRepository.save(newUser);
            UserDetails newUserDetails= UserDetails.builder()
                    .firstName(registerData.getFirstName())
                    .lastName(registerData.getLastName())
                    .email(registerData.getEmail())
                    .mobile(registerData.getMobile())
                    .address(registerData.getAddress())
                    .zipCode(registerData.getZipCode())
                    .country(registerData.getCountry())
                    .dob(registerData.getDob())
                    .userId(userId.getId())
                    .build();
            TokenDB newToken= TokenDB.builder()
                                    .userId(userId.getId())
                                    .createdAt(String.valueOf(System.currentTimeMillis()))
                                    .expiresAt(String.valueOf(System.currentTimeMillis() + 60 * 60 * 1000))
                                    .token(passwordEncoder.encode(userId.getId()+userId.getEmail()+System.currentTimeMillis()))
                                    .isUsed(false)
                                    .build();
            userDetailsRepository.save(newUserDetails);
            tokenDBRepository.save(newToken);
            responseBody.setBody("User registered successfully"+ newToken.getToken());
            responseBody.setStatus("201");
            return ResponseEntity.status(HttpStatusCode.valueOf(201)).body(responseBody);
        } catch (Exception e) {
            throw new CustomError("Unable to register user",500);
        }
    }
    
}
