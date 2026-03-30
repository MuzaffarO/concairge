package com.example.concairge.auth.dto;

import com.example.concairge.common.constants.OauthProvider;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OAuth2UserInfo {

    private String providerId;
    private OauthProvider provider;
    private String email;
    private String name;
    private String imageUrl;
}
