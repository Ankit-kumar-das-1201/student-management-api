package com.ankit.studentmanagement.controller;

import com.ankit.studentmanagement.dto.request.LoginRequest;
import com.ankit.studentmanagement.dto.response.LoginResponse;
import com.ankit.studentmanagement.service.impl.JwtServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    AuthenticationManager authenticationManager;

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

}
