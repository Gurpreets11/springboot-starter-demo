package com.gurpreet.demo.user.service;

import com.gurpreet.authstarter.password.PasswordResetUserProvider;
import com.gurpreet.demo.user.repository.UserRepository;
import com.gurpreet.starter.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Locale;
import java.util.Optional;

@Service
public class DemoPasswordResetUserProvider implements PasswordResetUserProvider {
    private final UserRepository users;

    public DemoPasswordResetUserProvider(UserRepository users) { this.users = users; }

    @Override
    @Transactional(readOnly = true)
    public Optional<UserContact> findByIdentifier(String identifier) {
        String value = identifier.strip().toLowerCase(Locale.ROOT);
        return (value.contains("@") ? users.findByEmail(value) : users.findByUsername(value))
                .map(user -> new UserContact(user.getUsername(), user.getEmail()));
    }

    @Override
    @Transactional
    public void updatePassword(String username, String encodedPassword) {
        var user = users.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setPassword(encodedPassword);
    }
}
