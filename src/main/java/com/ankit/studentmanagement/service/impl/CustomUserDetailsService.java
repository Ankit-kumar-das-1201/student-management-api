package com.ankit.studentmanagement.service.impl;

import com.ankit.studentmanagement.entity.CustomerUserDetails;
import com.ankit.studentmanagement.entity.Role;
import com.ankit.studentmanagement.entity.User;
import com.ankit.studentmanagement.repository.RoleRepository;
import com.ankit.studentmanagement.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private UserRepository userRepository;
    private RoleRepository roleRepository;

    public CustomUserDetailsService(UserRepository userRepository, RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        User user = userRepository.findByUsername(username)
                .orElseThrow( ()-> new UsernameNotFoundException("User notfound"));

        return new CustomerUserDetails(user);
    }

    @Transactional
    public User registerOrUpdate(String provider, OidcUser oidcUser){
        String providerSubject  = oidcUser.getSubject();
        Optional<User> existingUser =
                userRepository.findByProviderAndProviderSubject(provider, providerSubject);

        String name = oidcUser.getClaimAsString("name");
        String email = oidcUser.getClaimAsString("email");

        if(existingUser.isPresent()){
            User user = existingUser.get();
            user.setUsername(name);
            user.setEmail(email);
            return user;
        }
        User newUser = new User(name, email, provider, providerSubject);
        Role defaultRole = roleRepository.findByName("ROLE_USER").
                orElseThrow(()-> new RuntimeException("Default Role ROLE_USER not found"));
        newUser.getRoleSet().add(defaultRole);


        return userRepository.save(newUser);
    }

    public Optional<User> findByProviderAndProviderSubject(String provider , String providerSubject){
       return userRepository.findByProviderAndProviderSubject(provider, providerSubject);

    }
}
