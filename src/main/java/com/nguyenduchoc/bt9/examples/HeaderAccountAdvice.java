package com.nguyenduchoc.bt9.examples;

import java.security.Principal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
class HeaderAccountAdvice {
    private final UserRepository users;
    private final UserMapper mapper;
    private final org.springframework.core.env.Environment environment;

    HeaderAccountAdvice(UserRepository users, UserMapper mapper,
            org.springframework.core.env.Environment environment) {
        this.users = users;
        this.mapper = mapper;
        this.environment = environment;
    }

    @ModelAttribute("exerciseThree")
    boolean exerciseThree() {
        return environment.matchesProfiles("vi-du-3");
    }

    @ModelAttribute("account")
    UserSummary account(Principal principal) {
        if (principal == null) {
            return null;
        }
        return users.findByEmailIgnoreCase(principal.getName())
                .map(mapper::toSummary)
                .orElse(null);
    }
}
