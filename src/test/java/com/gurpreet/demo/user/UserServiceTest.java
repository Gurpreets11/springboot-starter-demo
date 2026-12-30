package com.gurpreet.demo.user;
import com.gurpreet.demo.user.dto.RegisterRequest;
import com.gurpreet.demo.user.entity.User;
import com.gurpreet.demo.user.repository.UserRepository;
import com.gurpreet.demo.user.service.UserService;
import com.gurpreet.authstarter.entity.Role;
import com.gurpreet.authstarter.repository.RoleRepository;
import com.gurpreet.starter.exception.DuplicateResourceException;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.util.Optional;
import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.*;
class UserServiceTest {
    UserRepository users=mock(UserRepository.class);
    RoleRepository roles=mock(RoleRepository.class);
    BCryptPasswordEncoder encoder=new BCryptPasswordEncoder();
    UserService service=new UserService(users,roles,encoder);
    @Test void registersWithEncodedPasswordAndDefaultRole() {
        when(roles.findByName("ROLE_USER")).thenReturn(Optional.of(new Role(1L,"ROLE_USER","User")));
        when(users.saveAndFlush(any(User.class))).thenAnswer(invocation -> {
            User user=invocation.getArgument(0);
            assertThat(encoder.matches("test-password-123",user.getPassword())).isTrue();
            return user;
        });
        var response=service.register(new RegisterRequest("Alice","Alice@example.com","test-password-123"));
        assertThat(response.username()).isEqualTo("alice");
        assertThat(response.roles()).containsExactly("ROLE_USER");
    }
    @Test void rejectsDuplicate() {
        when(users.existsByUsername("alice")).thenReturn(true);
        assertThatThrownBy(() -> service.register(new RegisterRequest("alice","alice@example.com","test-password-123"))).isInstanceOf(DuplicateResourceException.class);
        verify(users,never()).saveAndFlush(any());
    }
}
