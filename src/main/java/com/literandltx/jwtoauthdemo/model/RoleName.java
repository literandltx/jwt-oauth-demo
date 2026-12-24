package com.literandltx.jwtoauthdemo.model;

import org.springframework.security.core.GrantedAuthority;

public enum RoleName implements GrantedAuthority {
    USER,
    MODERATOR,
    ADMIN;

    public static final String ROLE = "ROLE_";

    @Override
    public String getAuthority() {
        return ROLE + name();
    }

}
