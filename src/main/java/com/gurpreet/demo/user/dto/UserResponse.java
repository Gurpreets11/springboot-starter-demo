package com.gurpreet.demo.user.dto;
import com.gurpreet.demo.user.entity.User;
import com.gurpreet.authstarter.entity.Role;
import java.util.List;
public record UserResponse(Long id, String username, String email, List<String> roles) {
    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getUsername(), user.getEmail(),
            user.getRoles().stream().map(Role::getName).sorted().toList());
    }
}
