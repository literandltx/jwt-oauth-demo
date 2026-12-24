package com.literandltx.jwtoauthdemo.repository;

import com.literandltx.jwtoauthdemo.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

}
