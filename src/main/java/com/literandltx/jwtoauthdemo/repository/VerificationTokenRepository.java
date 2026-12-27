package com.literandltx.jwtoauthdemo.repository;

import com.literandltx.jwtoauthdemo.model.VerificationToken;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VerificationTokenRepository extends JpaRepository<VerificationToken, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<VerificationToken> findByTokenHash(String tokenHash);

    @Modifying
    @Query("delete from VerificationToken t where t.user.id = :userId")
    void deleteAllByUserId(@Param("userId") Long userId);

}
