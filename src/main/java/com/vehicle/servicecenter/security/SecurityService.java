package com.vehicle.servicecenter.security;

import com.vehicle.servicecenter.entity.Customer;
import com.vehicle.servicecenter.entity.Mechanic;
import com.vehicle.servicecenter.entity.User;
import com.vehicle.servicecenter.enums.RoleName;
import com.vehicle.servicecenter.exception.ResourceNotFoundException;
import com.vehicle.servicecenter.repository.CustomerRepository;
import com.vehicle.servicecenter.repository.MechanicRepository;
import com.vehicle.servicecenter.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class SecurityService {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final MechanicRepository mechanicRepository;

    public SecurityService(UserRepository userRepository,
                           CustomerRepository customerRepository,
                           MechanicRepository mechanicRepository) {
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.mechanicRepository = mechanicRepository;
    }

    public Optional<User> getCurrentUserOptional() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            return Optional.empty();
        }
        if (auth.getPrincipal() instanceof CustomUserDetails cud) {
            return userRepository.findById(cud.getUserId());
        }
        return userRepository.findByEmailIgnoreCase(auth.getName());
    }

    public User getCurrentUser() {
        return getCurrentUserOptional()
                .orElseThrow(() -> new AccessDeniedException("Authentication required"));
    }

    public boolean isAdmin() {
        return getCurrentUserOptional()
                .map(u -> u.getRole().getName() == RoleName.ROLE_ADMIN)
                .orElse(false);
    }

    public boolean isMechanic() {
        return getCurrentUserOptional()
                .map(u -> u.getRole().getName() == RoleName.ROLE_MECHANIC)
                .orElse(false);
    }

    public boolean isCustomer() {
        return getCurrentUserOptional()
                .map(u -> u.getRole().getName() == RoleName.ROLE_CUSTOMER)
                .orElse(false);
    }

    public Customer getCurrentCustomer() {
        User user = getCurrentUser();
        return customerRepository.findByUser_Id(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found for current user"));
    }

    public Optional<Customer> getCurrentCustomerOptional() {
        return getCurrentUserOptional().flatMap(u -> customerRepository.findByUser_Id(u.getId()));
    }

    public Mechanic getCurrentMechanic() {
        User user = getCurrentUser();
        return mechanicRepository.findByUser_Id(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Mechanic profile not found for current user"));
    }

    public Optional<Mechanic> getCurrentMechanicOptional() {
        return getCurrentUserOptional().flatMap(u -> mechanicRepository.findByUser_Id(u.getId()));
    }

    public void assertCustomerOwnerOrAdmin(Long ownerCustomerId) {
        if (isAdmin()) {
            return;
        }
        if (isCustomer()) {
            Customer current = getCurrentCustomer();
            if (current.getId().equals(ownerCustomerId)) {
                return;
            }
        }
        throw new AccessDeniedException("You are not authorized to access this customer's data");
    }
}
