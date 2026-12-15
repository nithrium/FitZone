package com.fitzone.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Redirects authenticated users to their role-specific dashboard using
 * polymorphic User.getDefaultRedirectUrl().
 */
@Component
public class RoleBasedAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        Object principal = authentication.getPrincipal();
        if (principal instanceof FitZoneUserDetails details) {
            response.sendRedirect(request.getContextPath() + details.getUser().getDefaultRedirectUrl());
            return;
        }
        response.sendRedirect(request.getContextPath() + "/");
    }
}
