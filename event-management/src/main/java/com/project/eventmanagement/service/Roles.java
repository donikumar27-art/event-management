package com.project.eventmanagement.service;

import org.springframework.security.core.Authentication;

public final class Roles {
    private Roles() {}

    public static boolean has(Authentication a, String role) {
        return a.getAuthorities().stream().anyMatch(g -> g.getAuthority().equals("ROLE_" + role));
    }
}
