package com.vehicle.servicecenter.security;

import com.vehicle.servicecenter.entity.User;
import com.vehicle.servicecenter.enums.RoleName;
import com.vehicle.servicecenter.repository.UserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;

@Component
public class RoleBasedAuthSuccessHandler implements AuthenticationSuccessHandler {

    private final UserRepository userRepository;

    public RoleBasedAuthSuccessHandler(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        if (authentication.getPrincipal() instanceof CustomUserDetails cud) {
            User user = cud.getUser();
            user.setLastLoginAt(LocalDateTime.now());
            userRepository.save(user);

            RoleName role = user.getRole().getName();
            if (role == RoleName.ROLE_ADMIN) {
                response.sendRedirect("/admin/dashboard");
                return;
            } else if (role == RoleName.ROLE_MECHANIC) {
                response.sendRedirect("/mechanic/dashboard");
                return;
            } else if (role == RoleName.ROLE_CUSTOMER) {
                response.sendRedirect("/customer/dashboard");
                return;
            }
        }
        response.sendRedirect("/");
    }
}
