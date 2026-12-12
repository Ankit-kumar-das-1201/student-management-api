package com.ankit.studentmanagement.service;

import com.ankit.studentmanagement.dto.request.UserRegisterRequest;
import com.ankit.studentmanagement.dto.response.UserRegisterResponse;

public interface AuthService {

      UserRegisterResponse register(UserRegisterRequest userRegisterRequest);
}
