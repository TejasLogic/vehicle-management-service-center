package com.vehicle.servicecenter.service.impl;

import com.vehicle.servicecenter.dto.PasswordChangeDto;
import com.vehicle.servicecenter.dto.ProfileUpdateDto;
import com.vehicle.servicecenter.dto.RegisterCustomerDto;
import com.vehicle.servicecenter.entity.Customer;
import com.vehicle.servicecenter.entity.Mechanic;
import com.vehicle.servicecenter.entity.Role;
import com.vehicle.servicecenter.entity.User;
import com.vehicle.servicecenter.enums.AccountStatus;
import com.vehicle.servicecenter.enums.NotificationType;
import com.vehicle.servicecenter.enums.RoleName;
import com.vehicle.servicecenter.exception.BusinessException;
import com.vehicle.servicecenter.exception.DuplicateResourceException;
import com.vehicle.servicecenter.repository.CustomerRepository;
import com.vehicle.servicecenter.repository.MechanicRepository;
import com.vehicle.servicecenter.repository.RoleRepository;
import com.vehicle.servicecenter.repository.UserRepository;
import com.vehicle.servicecenter.service.AuthService;
import com.vehicle.servicecenter.service.NotificationService;
import com.vehicle.servicecenter.util.ReferenceCodeGenerator;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final CustomerRepository customerRepository;
    private final MechanicRepository mechanicRepository;
    private final PasswordEncoder passwordEncoder;
    private final NotificationService notificationService;

    public AuthServiceImpl(UserRepository userRepository,
                           RoleRepository roleRepository,
                           CustomerRepository customerRepository,
                           MechanicRepository mechanicRepository,
                           PasswordEncoder passwordEncoder,
                           NotificationService notificationService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.customerRepository = customerRepository;
        this.mechanicRepository = mechanicRepository;
        this.passwordEncoder = passwordEncoder;
        this.notificationService = notificationService;
    }

    @Override
    @Transactional
    public Customer registerCustomer(RegisterCustomerDto dto) {
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new BusinessException("Password and Confirm Password do not match.");
        }
        String email = dto.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("An account with email " + email + " already exists.");
        }

        Role customerRole = roleRepository.findByName(RoleName.ROLE_CUSTOMER)
                .orElseGet(() -> roleRepository.save(new Role(RoleName.ROLE_CUSTOMER, "Customer role")));

        User user = new User();
        user.setFullName(dto.getFullName().trim());
        user.setEmail(email);
        user.setPhone(dto.getPhone().trim());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRole(customerRole);
        user.setStatus(AccountStatus.ACTIVE);
        user = userRepository.save(user);

        Customer customer = new Customer();
        customer.setUser(user);
        customer.setCustomerCode(ReferenceCodeGenerator.generateUnique("CUS", user.getId()));
        customer.setAddress(dto.getAddress().trim());
        customer.setCity(dto.getCity().trim());
        customer.setState(dto.getState() != null ? dto.getState().trim() : null);
        customer.setPincode(dto.getPincode() != null ? dto.getPincode().trim() : null);
        customer.setRegistrationDate(LocalDate.now());
        customer = customerRepository.save(customer);

        notificationService.notify(
                user,
                NotificationType.GENERAL,
                "Welcome to AutoCare Pro!",
                "Your customer account (" + customer.getCustomerCode() + ") is ready. Register your vehicles to start booking services.",
                "/vehicles",
                true
        );
        notificationService.notifyAdmins(
                NotificationType.GENERAL,
                "New Customer Registered",
                user.getFullName() + " (" + customer.getCustomerCode() + ") joined the portal.",
                "/customers/" + customer.getId()
        );
        return customer;
    }

    @Override
    @Transactional
    public User updateProfile(User user, ProfileUpdateDto dto) {
        user.setFullName(dto.getFullName().trim());
        user.setPhone(dto.getPhone().trim());
        user = userRepository.save(user);

        if (user.getRole().getName() == RoleName.ROLE_CUSTOMER) {
            Customer customer = customerRepository.findByUser_Id(user.getId()).orElse(null);
            if (customer != null) {
                customer.setAddress(dto.getAddress());
                customer.setCity(dto.getCity());
                customer.setState(dto.getState());
                customer.setPincode(dto.getPincode());
                customerRepository.save(customer);
            }
        } else if (user.getRole().getName() == RoleName.ROLE_MECHANIC) {
            Mechanic mechanic = mechanicRepository.findByUser_Id(user.getId()).orElse(null);
            if (mechanic != null && dto.getAddress() != null) {
                mechanic.setAddress(dto.getAddress());
                mechanicRepository.save(mechanic);
            }
        }
        return user;
    }

    @Override
    @Transactional
    public void changePassword(User user, PasswordChangeDto dto) {
        if (!passwordEncoder.matches(dto.getCurrentPassword(), user.getPassword())) {
            throw new BusinessException("Current password is incorrect.");
        }
        if (!dto.getNewPassword().equals(dto.getConfirmPassword())) {
            throw new BusinessException("New password and confirmation do not match.");
        }
        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        userRepository.save(user);
    }
}
