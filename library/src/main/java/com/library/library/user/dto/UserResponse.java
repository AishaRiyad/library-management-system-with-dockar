package com.library.library.user.dto;

import com.library.library.user.Role;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UserResponse {
    private Long id;
    private String username;
    private Role role;
    private Boolean enabled;
    private Long createdAtEpoch;
}
