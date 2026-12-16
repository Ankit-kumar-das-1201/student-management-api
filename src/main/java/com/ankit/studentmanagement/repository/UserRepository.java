package com.ankit.studentmanagement.repository;

import com.ankit.studentmanagement.entity.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Integer> {

    @EntityGraph(attributePaths = "roleSet")
    Optional<User> findByUsername(String username);

    @EntityGraph(attributePaths = "roleSet")
    Optional<User> findByProviderAndProviderSubject(String provider, String providerSubject);

    boolean existsByUsername(String username);
}
