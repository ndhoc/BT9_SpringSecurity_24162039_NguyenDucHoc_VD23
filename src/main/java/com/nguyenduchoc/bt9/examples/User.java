package com.nguyenduchoc.bt9.examples;

import java.util.ArrayList;
import java.util.List;
import org.hibernate.annotations.Nationalized;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 254)
    private String email;
    
    @Column(nullable = false, unique = true, length = 40)
    private String username;

    @Column(length = 512)
    private String imageUrl;

    @Column(length = 160)
    private String imageId;

    @Column(nullable = false, length = 120)
    @Nationalized
    private String fullName;

    @Column(nullable = false, length = 100)
    private String password;

    @Column(nullable = false)
    private boolean enabled;
    
    @Column(length = 36)
    private String sessionVersion = java.util.UUID.randomUUID().toString();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    @OneToMany(mappedBy = "owner")
    private List<Product> products = new ArrayList<>();

    protected User() {
    }

    public User(String username, String email, String fullName, String password, Role role, boolean enabled) {
        this.username = username;
        this.email = email;
        this.fullName = fullName;
        this.password = password;
        this.role = role;
        this.enabled = enabled;
    }

    public String getSessionVersion() { return sessionVersion; }
    public void invalidateSessions() { sessionVersion = java.util.UUID.randomUUID().toString(); }
    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getImageUrl() { return imageUrl; }
    public String getImageId() { return imageId; }
    public void setUsername(String username) { this.username = username; }
    public void setEmail(String email) { this.email = email; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public void setRole(Role role) { this.role = role; }
    public void setPassword(String password) { this.password = password; }
    public void setImage(String url, String id) { this.imageUrl = url; this.imageId = id; }

    public String getEmail() {
        return email;
    }

    public String getFullName() {
        return fullName;
    }

    public String getPassword() {
        return password;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public List<Product> getProducts() { return products; }

    public Role getRole() {
        return role;
    }
}
