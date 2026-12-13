package com.ankit.studentmanagement.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(
            unique = true,
            nullable = false
    )
    private String username;

    @Column(
            nullable = true
    )
    String password;

     boolean enabled = true;

     @ManyToMany
     @JoinTable(
             name = "user_roles",
             joinColumns = @JoinColumn(name = "user_id"),
             inverseJoinColumns = @JoinColumn(name = "role_id")
     )
     Set<Role> roleSet = new HashSet<>();


     private String email;
     private String providerSubject;
     private String provider;

    public User(String username, String email,  String provider ,String providerSubject) {
        this.username = username;
        this.email = email;
        this.provider = provider;
        this.providerSubject = providerSubject;
    }
}
