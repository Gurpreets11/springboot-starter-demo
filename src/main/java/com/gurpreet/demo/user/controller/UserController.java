package com.gurpreet.demo.user.controller;
import com.gurpreet.demo.user.dto.*;
import com.gurpreet.demo.user.service.UserService;
import com.gurpreet.starter.response.*;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api")
public class UserController {
    private final UserService users;
    public UserController(UserService users) { this.users=users; }
    @PostMapping("/auth/register")
    public ResponseEntity<BaseResponse<UserResponse>> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(BaseResponse.success(users.register(request),"User registered",201));
    }
    @GetMapping("/users/me")
    public ResponseEntity<BaseResponse<UserResponse>> me(Authentication authentication) {
        return ResponseEntity.ok(BaseResponse.success(users.me(authentication.getName())));
    }
    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BaseResponse<PageResponse<UserResponse>>> list(@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size) {
        return ResponseEntity.ok(BaseResponse.success(users.list(page,size)));
    }
}
