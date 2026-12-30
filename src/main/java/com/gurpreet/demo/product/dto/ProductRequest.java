package com.gurpreet.demo.product.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public record ProductRequest(
    @NotBlank @Pattern(regexp="[A-Za-z0-9_-]{1,40}") String sku,
    @NotBlank @Size(max=120) String name,
    @NotNull @DecimalMin("0.00") @Digits(integer=10,fraction=2) BigDecimal price,
    @NotNull @PositiveOrZero Integer stock) {}
