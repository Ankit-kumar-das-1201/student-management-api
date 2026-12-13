package com.ankit.studentmanagement.controller;

import com.ankit.studentmanagement.dto.request.LoginRequest;
import com.ankit.studentmanagement.dto.request.UserRegisterRequest;
import com.ankit.studentmanagement.dto.response.LoginResponse;
import com.ankit.studentmanagement.dto.response.UserRegisterResponse;
import com.ankit.studentmanagement.service.AuthService;
import com.ankit.studentmanagement.service.impl.JwtServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    @Autowired
    AuthenticationManager authenticationManager;
    private AuthService authService;
    public AuthController(AuthService authService){
        this.authService = authService;
    }


    @Autowired
    private JwtServiceImpl jwtServiceImpl;
    @PostMapping("/login")
    public LoginResponse login(
            @RequestBody LoginRequest loginRequest){

        Authentication authenticationRequest =
                UsernamePasswordAuthenticationToken.unauthenticated(
                        loginRequest.getUsername(), loginRequest.getPassword()
                );

        Authentication authentication = authenticationManager.authenticate(authenticationRequest);

        String token = jwtServiceImpl.generateToken(authentication);


        return new LoginResponse(token);
    }
    @PostMapping("/register")
    public ResponseEntity<UserRegisterResponse> register(@RequestBody UserRegisterRequest userRegisterRequest){
        UserRegisterResponse userRegisterResponse =
                authService.register(userRegisterRequest);

        return ResponseEntity.ok(userRegisterResponse);
    }


}
