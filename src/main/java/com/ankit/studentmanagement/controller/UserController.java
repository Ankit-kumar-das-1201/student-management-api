package com.ankit.studentmanagement.controller;

import com.ankit.studentmanagement.dto.request.UserRegisterRequest;
import com.ankit.studentmanagement.dto.response.UserRegisterResponse;
import com.ankit.studentmanagement.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private AuthService authService;
    public UserController(AuthService authService){
        this.authService = authService;
    }

//    private PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
//
//    @GetMapping("/passwordEncoder")
//    public String password(){
//        System.out.println(passwordEncoder.encode("secret123"));
//        System.out.println(passwordEncoder.encode("secret123"));
//
//        System.out.println(passwordEncoder.matches(
//                "ankit@1234","secret123")
//        );
//
//
//     return "password encrypted";
//    }

    @GetMapping("/hello")
    public String sayHello(Authentication authentication){

        return "Hello , you are logged in as " + authentication.getName();
    }


    @PostMapping("/register")
    public ResponseEntity<UserRegisterResponse> register(@RequestBody UserRegisterRequest userRegisterRequest){
        UserRegisterResponse userRegisterResponse = 
                authService.register(userRegisterRequest);
        
     return ResponseEntity.ok(userRegisterResponse);
    }


}
