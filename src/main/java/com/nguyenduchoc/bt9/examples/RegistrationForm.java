package com.nguyenduchoc.bt9.examples;

import jakarta.validation.constraints.*;

public record RegistrationForm(
        @NotBlank @Pattern(regexp="[A-Za-z0-9_.-]{3,40}") String username,
        @NotBlank @Email @Size(max=254) String email,
        @NotBlank @Size(max=120) String fullName,
        @NotBlank @Size(max=72) String password,
        @NotBlank @Size(max=72) String confirmPassword) {
}
