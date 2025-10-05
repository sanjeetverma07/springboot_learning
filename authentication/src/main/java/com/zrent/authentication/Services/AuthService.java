package com.zrent.authentication.Services;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.zrent.authentication.Configuration.CustomError;
import com.zrent.authentication.Configuration.EncoderDecoder;
import com.zrent.authentication.DTO.LoginDTO;
import com.zrent.authentication.DTO.RegisterUserDTO;
import com.zrent.authentication.DTO.ResponseBody;
import com.zrent.authentication.DTO.UserDTO;
import com.zrent.authentication.Model.User;
import com.zrent.authentication.Services.Auth.RegisterLogin;
import com.zrent.authentication.Services.PasswordReset.PasswordReset;
import com.zrent.authentication.Services.Validation.Validation;
import com.zrent.authentication.repository.UserRepository;
import java.util.stream.Collectors;

@Service
public class AuthService {
    @Autowired
    private UserRepository userRepository;
    @Autowired 
    private RegisterLogin registerLogin;
    @Autowired
    private Validation validation;
    @Autowired
    private EncoderDecoder encoderDecoder;
    @Autowired
    private JWTService jwtService;
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    @Autowired
    private PasswordReset passwordReset;
    public ResponseEntity<?> getUsers() {
        try {
            List<User> users = userRepository.findAll();
            List<UserDTO> result = users.stream().map(user-> new UserDTO(user.getId(), user.getEmail(), user.getRoles())).collect(Collectors.toList());
            return ResponseEntity.status(HttpStatusCode.valueOf(200)).body(result);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatusCode.valueOf(500)).body("Error retrieving users");
        }
    }

    public ResponseEntity<?> login(LoginDTO loginData) {
        return registerLogin.login(loginData);
    }
    public ResponseEntity<?> register(RegisterUserDTO registerData) {
        return registerLogin.register(registerData);
    }

    public ResponseEntity<?> verifyUser(String userid, String token) {
        return validation.verifyUser(userid, token);
    }
    public ResponseEntity<?> verifyToken(String token) {
       return validation.verifyToken(token);
    }

    public ResponseEntity<?> logout(String token) {
        if(token == null || token.isEmpty()){
            throw new CustomError("Token is missing", 400);
        }
        if(!jwtService.verifyToken(token)){
            throw new CustomError("Token is invalid", 400);
        }
        Map<String, Object> data = jwtService.decodeJWT(token);
        final String key  = encoderDecoder.encode(String.valueOf(data.get("email")) + String.valueOf(data.get("issuedAt")));
        Date expiration = (Date) data.get("expiration");
        Date curr = new Date(System.currentTimeMillis());
        redisTemplate.opsForValue().set(key, "token", expiration.getTime() - curr.getTime());
        ResponseBody response = new ResponseBody("200","Logged out successfully");
        return ResponseEntity.status(HttpStatusCode.valueOf(200)).body(response);
    }
    public ResponseEntity<?> forgotPassword(String email) {
        return passwordReset.forgotPassword(email);
    }
    public ResponseEntity<?> changePassword(String newPassword, String token) {
        return passwordReset.changePassword(newPassword, token);
    }

}