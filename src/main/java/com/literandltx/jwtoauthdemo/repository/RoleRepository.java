package com.literandltx.jwtoauthdemo.repository;

import com.literandltx.jwtoauthdemo.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

}
