package com.example.concairge.auth.service;

import com.example.concairge.auth.dto.OAuth2UserInfo;
import com.example.concairge.auth.entity.User;
import com.example.concairge.auth.repository.UserRepository;
import com.example.concairge.common.constants.OauthProvider;
import com.example.concairge.common.constants.UserRole;
import com.example.concairge.common.constants.UserStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class OAuth2UserService extends DefaultOAuth2UserService {

    private final UserRepository userRepository;

    @Override
    @Transactional
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oauth2User = super.loadUser(userRequest);

        try {
            return processOAuth2User(userRequest, oauth2User);
        } catch (Exception ex) {
            log.error("Error processing OAuth2 user", ex);
            throw new OAuth2AuthenticationException(ex.getMessage());
        }
    }

    private OAuth2User processOAuth2User(OAuth2UserRequest userRequest, OAuth2User oauth2User) {
        String registrationId = userRequest.getClientRegistration().getRegistrationId();
        OAuth2UserInfo userInfo = extractUserInfo(registrationId, oauth2User.getAttributes());

        if (userInfo.getEmail() == null || userInfo.getEmail().isEmpty()) {
            throw new OAuth2AuthenticationException("Email not found from OAuth2 provider");
        }

        User user = userRepository.findByEmail(userInfo.getEmail())
                .map(existingUser -> updateExistingUser(existingUser, userInfo))
                .orElseGet(() -> createNewUser(userInfo));

        return oauth2User;
    }

    private OAuth2UserInfo extractUserInfo(String registrationId, Map<String, Object> attributes) {
        if ("google".equals(registrationId)) {
            return OAuth2UserInfo.builder()
                    .providerId((String) attributes.get("sub"))
                    .provider(OauthProvider.GOOGLE)
                    .email((String) attributes.get("email"))
                    .name((String) attributes.get("name"))
                    .imageUrl((String) attributes.get("picture"))
                    .build();
        }
        throw new OAuth2AuthenticationException("Unsupported OAuth2 provider: " + registrationId);
    }

    private User updateExistingUser(User existingUser, OAuth2UserInfo userInfo) {
        if (existingUser.getOauthProvider() == null) {
            // Link OAuth account to existing email/password account
            existingUser.setOauthProvider(userInfo.getProvider());
            existingUser.setOauthProviderId(userInfo.getProviderId());
        }
        existingUser.setEmailVerified(true);
        existingUser.setStatus(UserStatus.ACTIVE);

        return userRepository.save(existingUser);
    }

    private User createNewUser(OAuth2UserInfo userInfo) {
        String login = generateLoginFromEmail(userInfo.getEmail());

        User newUser = User.builder()
                .email(userInfo.getEmail())
                .login(login)
                .role(UserRole.RENTER) // Default role for OAuth users
                .status(UserStatus.ACTIVE)
                .emailVerified(true)
                .oauthProvider(userInfo.getProvider())
                .oauthProviderId(userInfo.getProviderId())
                .build();

        return userRepository.save(newUser);
    }

    private String generateLoginFromEmail(String email) {
        String baseLogin = email.substring(0, email.indexOf("@")).replaceAll("[^a-zA-Z0-9_-]", "");
        String login = baseLogin;
        int counter = 1;

        while (userRepository.existsByLogin(login)) {
            login = baseLogin + counter++;
        }

        return login;
    }
}
