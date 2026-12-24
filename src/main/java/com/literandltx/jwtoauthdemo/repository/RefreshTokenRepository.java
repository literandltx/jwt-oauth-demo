package com.literandltx.jwtoauthdemo.repository;

import com.literandltx.jwtoauthdemo.model.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
}

