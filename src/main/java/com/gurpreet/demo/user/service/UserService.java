package com.gurpreet.demo.user.service;
import com.gurpreet.demo.user.dto.*;
import com.gurpreet.demo.user.entity.User;
import com.gurpreet.demo.user.repository.UserRepository;
import com.gurpreet.authstarter.repository.RoleRepository;
import com.gurpreet.starter.exception.*;
import com.gurpreet.starter.response.PageResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
@Service
public class UserService {
    private final UserRepository users;
    private final RoleRepository roles;
    private final PasswordEncoder encoder;
    public UserService(UserRepository users, RoleRepository roles, PasswordEncoder encoder) {
        this.users=users; this.roles=roles; this.encoder=encoder;
    }
    @Transactional
    public UserResponse register(RegisterRequest request) {
        String username=request.username().toLowerCase(Locale.ROOT);
        String email=request.email().toLowerCase(Locale.ROOT);
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72)
            throw new BadRequestException("Password exceeds 72 UTF-8 bytes");
        if (users.existsByUsername(username) || users.existsByEmail(email))
            throw new DuplicateResourceException("Username or email already registered");
        var role=roles.findByName("ROLE_USER").orElseThrow(() -> new IllegalStateException("Default role missing"));
        User user=new User();
        user.setUsername(username); user.setEmail(email);
        user.setPassword(encoder.encode(request.password()));
        user.getRoles().add(role);
        try { return UserResponse.from(users.saveAndFlush(user)); }
        catch (DataIntegrityViolationException ex) {
            // PostgreSQL unique violation; do not disguise other integrity failures.
            for (Throwable cause=ex; cause!=null; cause=cause.getCause()) {
                if (cause instanceof java.sql.SQLException sql && "23505".equals(sql.getSQLState()))
                    throw new DuplicateResourceException("Username or email already registered");
            }
            throw ex;
        }
    }
    @Transactional(readOnly=true)
    public UserResponse me(String username) {
        return users.findByUsername(username).map(UserResponse::from)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
    @Transactional(readOnly=true)
    public PageResponse<UserResponse> list(int page,int size) {
        if(page<0 || size<1 || size>100) throw new BadRequestException("Invalid page or size (1-100)");
        return PageResponse.from(users.findAll(PageRequest.of(page,size,Sort.by("id"))).map(UserResponse::from));
    }
}
