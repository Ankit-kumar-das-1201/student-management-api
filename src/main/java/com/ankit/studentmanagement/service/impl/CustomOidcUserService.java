package com.ankit.studentmanagement.service.impl;

import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

@Service
public class CustomOidcUserService implements OAuth2UserService<OidcUserRequest, OidcUser> {

    private final OidcUserService oidcUserService = new OidcUserService();

    @Autowired
     private CustomUserDetailsService customUserDetailsService;

    @Override
    public  @Nullable OidcUser loadUser(
            OidcUserRequest userRequest)
            throws OAuth2AuthenticationException {
    //Let spring dp the full oidc work
        OidcUser oidcUser= oidcUserService.loadUser(userRequest);
        String provider = userRequest.getClientRegistration().getRegistrationId();

        customUserDetailsService.registerOrUpdate(provider, oidcUser);


        return oidcUser;
    }


}
