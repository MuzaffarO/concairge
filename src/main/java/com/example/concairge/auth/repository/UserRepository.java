package com.example.concairge.auth.repository;

import com.example.concairge.auth.entity.User;
import com.example.concairge.common.constants.OauthProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    Optional<User> findByLogin(String login);

    Optional<User> findByOauthProviderAndOauthProviderId(OauthProvider provider, String providerId);

    boolean existsByEmail(String email);

    boolean existsByLogin(String login);
}
