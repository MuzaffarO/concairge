package com.example.concairge.user.dto;

import com.example.concairge.common.constants.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserSummaryResponse {

    private Long id;
    private String login;
    private String email;
    private UserRole role;
    private Boolean emailVerified;
    private String firstName;
    private String lastName;
    private String photoUrl;
}
