package com.ankit.studentmanagement.security;

import com.ankit.studentmanagement.entity.User;
import com.ankit.studentmanagement.repository.UserRepository;
import com.ankit.studentmanagement.service.JwtService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Component
public class OauthAuthenticationSuccessHandler  implements AuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final ObjectMapper objectMapper  = new ObjectMapper();

    public OauthAuthenticationSuccessHandler(UserRepository userRepository, JwtService jwtService) {
        this.userRepository = userRepository;
        this.jwtService = jwtService;
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request, HttpServletResponse response, Authentication authentication)
            throws IOException {

        OidcUser oidcUser = (OidcUser)authentication.getPrincipal();
        User user = userRepository.findByProviderAndProviderSubject("google", oidcUser.getSubject())
                .orElseThrow(() -> new RuntimeException("OAuth2 user not found after login"));

        List<SimpleGrantedAuthority> authorities = user.getRoleSet()
                .stream()
                .map(role -> new SimpleGrantedAuthority(role.getName()))
                .toList();

        Authentication appAuth = new UsernamePasswordAuthenticationToken(
                user.getUsername(),
                null,
                authorities
        );

        String token = jwtService.generateToken(appAuth);

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(response.getWriter(), Map.of(
                "accessToken", token,
                "tokenType", "Bearer"
        ));
    }



}
