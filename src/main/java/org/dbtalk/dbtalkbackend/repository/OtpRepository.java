package org.dbtalk.dbtalkbackend.repository;

import org.dbtalk.dbtalkbackend.entity.Otp;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OtpRepository extends JpaRepository<Otp, Long> {
    Optional<Otp> findByMobile(String mobile);
    Optional<Otp> findTopByMobileOrderByExpiryTimeDesc(String mobile);
}
