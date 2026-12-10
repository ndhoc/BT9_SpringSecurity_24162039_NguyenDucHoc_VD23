package com.nguyenduchoc.bt9.examples;


import java.time.Instant;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.CreationTimestamp;
import jakarta.persistence.*;

@Entity
@Table(name = "otp_tokens")
public class OtpToken {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    @CreationTimestamp
    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(nullable = false, updatable = false)
    private Instant createdAt;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    User user;
    @Column(nullable = false, length = 30)
    String purpose;
    @Column(nullable = false, length = 100)
    String secret;
    @Column(nullable = false)
    Instant expiresAt;
    @Column(nullable = false)
    int attempts;

    public Instant getCreatedAt() { return createdAt; }

    protected OtpToken() {
    }

    OtpToken(User user, String purpose, String secret, Instant expiresAt) {
        this.user = user;
        this.purpose = purpose;
        this.secret = secret;
        this.expiresAt = expiresAt;
    }
}
