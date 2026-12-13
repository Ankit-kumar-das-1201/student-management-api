 package com.ankit.studentmanagement.dto.response;

import java.util.Set;

public record UserProfileResponse(
        Integer id,
        String username,
        String email,
        String provider,
        Set<String> roles
) {}