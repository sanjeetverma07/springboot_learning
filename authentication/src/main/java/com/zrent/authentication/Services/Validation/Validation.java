package com.zrent.authentication.Services.Validation;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import com.zrent.authentication.Configuration.CustomError;
import com.zrent.authentication.DTO.ResponseBody;
import com.zrent.authentication.Model.TokenDB;
import com.zrent.authentication.Model.User;
import com.zrent.authentication.Services.JWTService;
import com.zrent.authentication.repository.TokenDBRepository;
import com.zrent.authentication.repository.UserRepository;

@Controller
public class Validation {
    @Autowired
    private JWTService jwtService;
    @Autowired
    private ResponseBody responseBody;
    @Autowired
    private TokenDBRepository tokenDBRepository;
    @Autowired
    private UserRepository userRepository;

    public ResponseEntity<?> verifyUser(String userid, String token) {
        try {
            responseBody.setStatus("200");
            if (userid == null || token == null || userid.isEmpty() || token.isEmpty()) {
                throw new CustomError("UserID and Token are required", 400);
            }
            TokenDB t = tokenDBRepository.findByUserId(userid);
            if (t == null) {
                throw new CustomError("No token found for the user", 404);
            }
            if (t.isUsed()) {
                throw new CustomError("Token already used", 400);
            }
            if (Long.valueOf(t.getExpiresAt()) < System.currentTimeMillis()) {
                throw new CustomError("Token expired", 400);
            }
            if (t.getToken().equals(token)) {
                User currUser = userRepository.findById(userid).orElse(null);
                if (currUser == null) {
                    throw new CustomError("User not found", 404);
                }
                currUser.setVerified(true);
                userRepository.save(currUser);
                t.setUsed(true);
                tokenDBRepository.save(t);
                return ResponseEntity.status(HttpStatus.valueOf(200)).body(responseBody);
            }
            throw new CustomError("Invalid Token", 401);
        } catch (CustomError e) {
            throw e;
        } catch (Exception e) {
            throw new CustomError("Something went wrong during token verification", 500);
        }
    }

    public ResponseEntity<?> verifyToken(String token) {
        if (jwtService.verifyToken(token)) {
            responseBody.setStatus("200");
            responseBody.setBody("Valid Token");
            return ResponseEntity.status(HttpStatusCode.valueOf(200)).body(responseBody);
        }
        responseBody.setStatus("401");
        responseBody.setBody("Invalid Token");
        return ResponseEntity.status(HttpStatusCode.valueOf(401)).body(responseBody);
    }
}
