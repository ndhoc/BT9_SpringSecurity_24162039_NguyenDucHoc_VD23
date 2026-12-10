package com.nguyenduchoc.bt9.examples;


import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OtpRepository extends JpaRepository<OtpToken, Long> {
    Optional<OtpToken> findByUserIdAndPurpose(Long userId, String purpose);
    void deleteByUserId(Long id);
}
