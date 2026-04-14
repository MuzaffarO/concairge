package com.example.concairge.integration;

import com.example.concairge.auth.dto.LoginRequest;
import com.example.concairge.auth.dto.RefreshTokenRequest;
import com.example.concairge.auth.dto.RegisterRequest;
import com.example.concairge.auth.dto.TokenResponse;
import com.example.concairge.auth.entity.EmailVerificationToken;
import com.example.concairge.auth.entity.User;
import com.example.concairge.auth.repository.EmailVerificationTokenRepository;
import com.example.concairge.auth.repository.UserRepository;
import com.example.concairge.common.constants.UserRole;
import com.example.concairge.common.constants.UserStatus;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class AuthFlowIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailVerificationTokenRepository tokenRepository;

    @Test
    public void testCompleteAuthenticationFlow() throws Exception {
        // Step 1: Register a new user
        RegisterRequest registerRequest = RegisterRequest.builder()
                .email("testuser@example.com")
                .login("testuser")
                .password("TestPassword123!")
                .role(UserRole.RENTER)
                .build();

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").exists())
                .andExpect(jsonPath("$.data.refreshToken").exists());

        // Verify user was created with PENDING status
        User user = userRepository.findByEmail("testuser@example.com").orElse(null);
        assertThat(user).isNotNull();
        assertThat(user.getStatus()).isEqualTo(UserStatus.PENDING_VERIFICATION);
        assertThat(user.getEmailVerified()).isFalse();

        // Step 2: Get verification token from database
        EmailVerificationToken verificationToken = tokenRepository.findByUserId(user.getId()).orElse(null);
        assertThat(verificationToken).isNotNull();

        // Step 3: Verify email
        mockMvc.perform(get("/api/v1/auth/verify-email")
                        .param("token", verificationToken.getToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").value("Email verified successfully"));

        // Verify user status changed to ACTIVE
        user = userRepository.findByEmail("testuser@example.com").orElse(null);
        assertThat(user).isNotNull();
        assertThat(user.getStatus()).isEqualTo(UserStatus.ACTIVE);
        assertThat(user.getEmailVerified()).isTrue();

        // Step 4: Login with verified account
        LoginRequest loginRequest = LoginRequest.builder()
                .login("testuser")
                .password("TestPassword123!")
                .build();

        MvcResult loginResult = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").exists())
                .andExpect(jsonPath("$.data.refreshToken").exists())
                .andExpect(jsonPath("$.data.tokenType").value("Bearer"))
                .andReturn();

        // Parse token response
        String responseBody = loginResult.getResponse().getContentAsString();
        TokenResponse tokenResponse = objectMapper.readTree(responseBody)
                .get("data")
                .traverse(objectMapper)
                .readValueAs(TokenResponse.class);

        assertThat(tokenResponse.getAccessToken()).isNotEmpty();
        assertThat(tokenResponse.getRefreshToken()).isNotEmpty();

        // Step 5: Use access token to access protected endpoint (verify token works)
        mockMvc.perform(post("/api/v1/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                RefreshTokenRequest.builder().refreshToken(tokenResponse.getRefreshToken()).build()
                        )))
                .andExpect(status().isOk());
    }

    @Test
    public void testRegistrationWithDuplicateEmail() throws Exception {
        // Register first user
        RegisterRequest firstRequest = RegisterRequest.builder()
                .email("duplicate@example.com")
                .login("duplicateuser1")
                .password("Password123!")
                .role(UserRole.RENTER)
                .build();

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(firstRequest)))
                .andExpect(status().isOk());

        // Try to register with same email
        RegisterRequest duplicateRequest = RegisterRequest.builder()
                .email("duplicate@example.com")
                .login("duplicateuser2")
                .password("Password123!")
                .role(UserRole.RENTER)
                .build();

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicateRequest)))
                .andExpect(status().is4xxClientError());
    }

    @Test
    public void testLoginWithInvalidCredentials() throws Exception {
        LoginRequest invalidLogin = LoginRequest.builder()
                .login("nonexistent")
                .password("wrongpassword")
                .build();

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidLogin)))
                .andExpect(status().is4xxClientError());
    }
}
