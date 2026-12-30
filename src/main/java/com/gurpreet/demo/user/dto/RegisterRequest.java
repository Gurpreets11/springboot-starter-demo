package com.gurpreet.demo.user.dto;
import jakarta.validation.constraints.*;
public record RegisterRequest(
    @NotBlank @Size(min=3,max=100) @Pattern(regexp="[a-zA-Z0-9._-]+") String username,
    @NotBlank @Email @Size(max=150) String email,
    @NotBlank @Size(min=12,max=72) String password
) {}
