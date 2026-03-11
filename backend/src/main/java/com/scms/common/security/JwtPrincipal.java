package com.scms.common.security;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.io.Serializable;

/**
 * Lightweight principal stored in SecurityContext after JWT validation.
 * Avoids loading User entity on every request.
 */
@Getter
@AllArgsConstructor
public class JwtPrincipal implements Serializable {

    private final Long userId;
    private final String email;
    private final String role;
}
