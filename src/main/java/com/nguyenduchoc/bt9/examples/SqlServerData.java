package com.nguyenduchoc.bt9.examples;


import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@Profile("sqlserver & vi-du-3")
class SqlServerData {
    @Bean
    CommandLineRunner initializeRoles(RoleRepository roles, UserRepository users, PasswordEncoder encoder,
            @Value("${app.admin.email}") String email, @Value("${app.admin.password}") String password) {
        return args -> {
            roles.findByName("USER").orElseGet(() -> roles.save(new Role("USER")));
            Role admin = roles.findByName("ADMIN").orElseGet(() -> roles.save(new Role("ADMIN")));
            if (!email.isBlank() && !password.isBlank() && users.findByEmailIgnoreCase(email.strip()).isEmpty()) {
                AccountService.checkPassword(password);
                users.save(new User("admin", email.strip().toLowerCase(Locale.ROOT), "Quản trị viên",
                        encoder.encode(password), admin, true));
            }
        };
    }
}
