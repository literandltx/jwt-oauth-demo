package com.literandltx.jwtoauthdemo.repository;

import com.literandltx.jwtoauthdemo.model.Role;
import com.literandltx.jwtoauthdemo.model.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByName(RoleName name);

}
