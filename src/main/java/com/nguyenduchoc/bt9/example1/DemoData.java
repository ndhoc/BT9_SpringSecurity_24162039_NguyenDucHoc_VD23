package com.nguyenduchoc.bt9.example1;

import java.util.Map;
import com.nguyenduchoc.bt9.DemoAccount;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@Profile("!sqlserver")
class DemoData {
    @Bean
    CommandLineRunner seedUsers(RoleRepository roles, UserRepository users, PasswordEncoder encoder) {
        return args -> {
            Role admin = roles.findByName("ADMIN").orElseGet(() -> roles.save(new Role("ADMIN")));
            Role member = roles.findByName("USER").orElseGet(() -> roles.save(new Role("USER")));

            Map<String, Role> demoRoles = Map.of("ADMIN", admin, "USER", member);
            for (DemoAccount account : DemoAccount.ALL) {
                if (users.findByEmailIgnoreCase(account.email()).isEmpty()) {
                    users.save(new User(account.email(), account.fullName(),
                            encoder.encode(account.password()), demoRoles.get(account.roleName())));
                }
            }
        };
    }
}
