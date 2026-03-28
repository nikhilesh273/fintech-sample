package com.fintech.app.repository;

import com.fintech.app.model.Otp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface OtpRepository extends JpaRepository<Otp, Long> {
    Optional<Otp> findTopByMobileOrderByCreatedAtDesc(String mobile);
    void deleteByMobile(String mobile);
}