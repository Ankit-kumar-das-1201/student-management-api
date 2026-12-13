package com.ankit.studentmanagement.controller;

import com.ankit.studentmanagement.dto.request.UserRegisterRequest;
import com.ankit.studentmanagement.dto.response.UserProfileResponse;
import com.ankit.studentmanagement.dto.response.UserRegisterResponse;
import com.ankit.studentmanagement.entity.Role;
import com.ankit.studentmanagement.entity.User;
import com.ankit.studentmanagement.repository.UserRepository;
import com.ankit.studentmanagement.service.AuthService;
import com.ankit.studentmanagement.service.impl.CustomOidcUserService;
import com.ankit.studentmanagement.service.impl.CustomUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static java.util.Arrays.stream;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {


    @Autowired
    private CustomUserDetailsService customUserDetailsService;
    @Autowired
    private UserRepository userRepository;


    @GetMapping("/me")
    public ResponseEntity<UserProfileResponse> getCurrentUser(Authentication authentication){
        User user;
        if(authentication.getPrincipal() instanceof OidcUser oidcUser){
            user = userRepository.findByProviderAndProviderSubject("google", oidcUser.getSubject())
                    .orElseThrow();
        }else{
            user = userRepository.findByUsername(authentication.getName())
                    .orElseThrow(()-> new RuntimeException("User not found"));
        }
        Set<String> roles = user.getRoleSet()
                .stream()
                .map(Role :: getName)
                .collect(Collectors.toSet());
        UserProfileResponse response = new UserProfileResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getProvider() != null ? user.getProvider() : "local",
                roles
        );

        return ResponseEntity.ok(response);
    }


}
