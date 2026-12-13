package com.ankit.studentmanagement.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Service;

import javax.print.DocFlavor;

@Getter
@Setter
@AllArgsConstructor
public class LoginResponse {
    private String accessToken;
}
