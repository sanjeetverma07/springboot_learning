package com.zrent.authentication.Controller;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.zrent.authentication.Configuration.CustomError;
import com.zrent.authentication.DTO.LoginDTO;
import com.zrent.authentication.DTO.RegisterUserDTO;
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
    public ResponseEntity<?> register(@RequestBody RegisterUserDTO registerData){
        return authService.register(registerData);
    }
    @PostMapping("/resetpassword")
    public ResponseEntity<?> changePassword(@RequestBody LoginDTO data, @RequestHeader("Authentication") String token) {
        // String newPassword = data.getPassword(); // extract the new password
        // if (newPassword == null || newPassword.isEmpty()) {
        //     return ResponseEntity.badRequest().body("New password is required");
        // }
        return authService.changePassword(data.getPassword(), token);
    }
    @PostMapping("/forgotpassword")
    public ResponseEntity<?> forgotPassword(@RequestBody LoginDTO data) {
    // String email = request.get("email"); // extract the email
    // if (email == null || email.isEmpty()) {
    //     return ResponseEntity.badRequest().body("Email is required");
    // }
        return authService.forgotPassword(data.getEmail());
    }
    @GetMapping("/verify")
    public ResponseEntity<?> verifyUser(@RequestParam("userid") String userid, @RequestParam("token") String token){
        return authService.verifyUser(userid, token);
    }
    @GetMapping("/verifytoken")
    public ResponseEntity<?> verifyToken(@RequestHeader("Authentication") String token){
        if(token == null || token.isEmpty()){
            throw new CustomError("Token is missing", 400);
        }
        return authService.verifyToken(token);
    }
    @GetMapping("/logout")
    public ResponseEntity<?> logout(@RequestHeader("Authentication") String token){
        return authService.logout(token);
    }
}