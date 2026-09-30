package com.mustang.otp.repository;

import com.mustang.otp.entity.OtpRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OtpRepository extends JpaRepository<OtpRecord, Long> {

    Optional<OtpRecord> findTopByUserIdIgnoreCaseAndUserRoleIgnoreCaseAndVerifiedFalseOrderByCreatedAtDesc(
            String userId, String userRole);

    Optional<OtpRecord> findTopByUserIdIgnoreCaseAndUserRoleIgnoreCaseAndOtpCodeAndVerifiedFalseOrderByCreatedAtDesc(
            String userId, String userRole, String otpCode);
}
