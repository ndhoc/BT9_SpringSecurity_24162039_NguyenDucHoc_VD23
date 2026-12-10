package com.nguyenduchoc.bt9.examples;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository users;

    public CustomUserDetailsService(UserRepository users) {
        this.users = users;
    }

    @Override
    public UserDetails loadUserByUsername(String email) {
        String login = email.strip();
        User user = (login.contains("@") ? users.findByEmailIgnoreCase(login) : users.findByUsernameIgnoreCase(login))
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        return new SignedInUser(user);
    }

    static final class SignedInUser extends org.springframework.security.core.userdetails.User {
        private final String sessionVersion;

        SignedInUser(User user) {
            super(user.getEmail(), user.getPassword(), user.isEnabled(), true, true, true,
                    java.util.List.of(new org.springframework.security.core.authority.SimpleGrantedAuthority(
                            "ROLE_" + user.getRole().getName())));
            sessionVersion = user.getSessionVersion();
        }

        boolean isCurrent(User user) {
            return user.isEnabled() && java.util.Objects.equals(sessionVersion, user.getSessionVersion());
        }
    }
}
