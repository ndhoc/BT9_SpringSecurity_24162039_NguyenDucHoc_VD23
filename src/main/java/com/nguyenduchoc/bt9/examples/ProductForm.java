package com.nguyenduchoc.bt9.examples;


import java.math.BigDecimal;
import jakarta.validation.constraints.*;

public record ProductForm(@NotBlank @Size(max=120) String name,
        @Size(max=500) String description,
        @NotNull @DecimalMin("0.00") @Digits(integer=12, fraction=2) BigDecimal price) {
}
