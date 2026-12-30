package com.gurpreet.demo.user;

import com.gurpreet.demo.user.entity.User;
import com.gurpreet.demo.user.repository.UserRepository;
import com.gurpreet.demo.user.service.DemoPasswordResetUserProvider;
import org.junit.jupiter.api.Test;
import java.util.Optional;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class DemoPasswordResetUserProviderTest {
    private final UserRepository users = mock(UserRepository.class);
    private final DemoPasswordResetUserProvider provider = new DemoPasswordResetUserProvider(users);

    @Test void resolvesEmail() {
        User user = new User(); user.setUsername("alice"); user.setEmail("alice@example.com");
        when(users.findByEmail("alice@example.com")).thenReturn(Optional.of(user));
        assertThat(provider.findByIdentifier(" ALICE@example.com ").orElseThrow().username()).isEqualTo("alice");
    }
    @Test void unknownUsernameReturnsEmpty() {
        when(users.findByUsername("missing")).thenReturn(Optional.empty());
        assertThat(provider.findByIdentifier("missing")).isEmpty();
    }
    @Test void storesAlreadyEncodedPassword() {
        User user = new User();
        when(users.findByUsername("alice")).thenReturn(Optional.of(user));
        provider.updatePassword("alice", "encoded-value");
        assertThat(user.getPassword()).isEqualTo("encoded-value");
    }
}
