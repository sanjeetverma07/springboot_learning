package com.zrent.authentication.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;

import com.zrent.authentication.DTO.LoginDTO;
import com.zrent.authentication.Model.User;
import com.zrent.authentication.Services.AuthService;

@Controller
@RequestMapping("/auth")
public class AuthController {
    @Autowired
    private AuthService authService;

    @GetMapping("/users")
    public ResponseEntity<?> getUsers(){
        return authService.getUsers();
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginDTO loginData){
        return authService.login(loginData);
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User registerData){
        return authService.register(registerData);
    }

    @GetMapping("/verifytoken")
    public ResponseEntity<?> verifyToken(@RequestHeader("Authentication") String token){
        return authService.verifyToken(token);
    }
}