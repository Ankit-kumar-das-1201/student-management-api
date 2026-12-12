package com.ankit.studentmanagement.dto.request;

import lombok.Getter;
import lombok.Setter;
import org.springframework.web.bind.annotation.GetMapping;

@Setter
@Getter
public class UserRegisterRequest {

    private String username;

    private String password;
}
