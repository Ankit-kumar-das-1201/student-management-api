package com.ankit.studentmanagement.service.impl;

import com.ankit.studentmanagement.entity.Role;
import com.ankit.studentmanagement.entity.User;
import com.ankit.studentmanagement.repository.UserRepository;
import com.ankit.studentmanagement.service.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class JwtServiceImpl implements JwtService {

    @Autowired
    private JwtEncoder jwtEncoder;

    @Autowired
    private UserRepository userRepository;

    @Value("${jwt.issuer}")
    private String issuer;

    @Value("${jwt.expiry}")
    private Long expiry;

    @Override
    public String generateToken(Authentication authentication) {
        Instant now = Instant.now();

        String subject;
        List<String> authorities;

        if (authentication.getPrincipal() instanceof OidcUser oidcUser) {
            User user = userRepository
                    .findByProviderAndProviderSubject("google", oidcUser.getSubject())
                    .orElseThrow(() -> new RuntimeException("Google user not found"));
            subject = user.getUsername();
            authorities = user.getRoleSet()
                    .stream()
                    .map(Role::getName)
                    .toList();
        } else {
            subject = authentication.getName();
            authorities = authentication.getAuthorities()
                    .stream()
                    .map(GrantedAuthority::getAuthority)
                    .toList();
        }

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .issuedAt(now)
                .expiresAt(now.plusSeconds(expiry))
                .subject(subject)
                .claim("authorities", authorities)
                .build();

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256)
                .type("JWT")
                .build();

        Jwt jwt = jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims)
        );

        return jwt.getTokenValue();
    }
}