package com.vehicle.servicecenter.service.impl;

import com.vehicle.servicecenter.dto.CustomerFormDto;
import com.vehicle.servicecenter.entity.Customer;
import com.vehicle.servicecenter.entity.Role;
import com.vehicle.servicecenter.entity.User;
import com.vehicle.servicecenter.enums.AccountStatus;
import com.vehicle.servicecenter.enums.RoleName;
import com.vehicle.servicecenter.exception.BusinessException;
import com.vehicle.servicecenter.exception.DuplicateResourceException;
import com.vehicle.servicecenter.exception.ResourceNotFoundException;
import com.vehicle.servicecenter.repository.*;
import com.vehicle.servicecenter.service.CustomerService;
import com.vehicle.servicecenter.util.ReferenceCodeGenerator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final VehicleRepository vehicleRepository;
    private final AppointmentRepository appointmentRepository;
    private final ServiceJobRepository serviceJobRepository;
    private final PasswordEncoder passwordEncoder;

    public CustomerServiceImpl(CustomerRepository customerRepository,
                               UserRepository userRepository,
                               RoleRepository roleRepository,
                               VehicleRepository vehicleRepository,
                               AppointmentRepository appointmentRepository,
                               ServiceJobRepository serviceJobRepository,
                               PasswordEncoder passwordEncoder) {
        this.customerRepository = customerRepository;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.vehicleRepository = vehicleRepository;
        this.appointmentRepository = appointmentRepository;
        this.serviceJobRepository = serviceJobRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public Page<Customer> searchCustomers(String search, AccountStatus status, String city, Pageable pageable) {
        return customerRepository.searchCustomers(search, status, city, pageable);
    }

    @Override
    public List<Customer> findAll() {
        return customerRepository.findAll();
    }

    @Override
    public List<String> getDistinctCities() {
        return customerRepository.findDistinctCities();
    }

    @Override
    public Customer findById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + id));
    }

    @Override
    @Transactional
    public Customer createCustomer(CustomerFormDto dto) {
        String email = dto.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("Email already registered: " + email);
        }
        String rawPassword = (dto.getPassword() != null && !dto.getPassword().isBlank()) ? dto.getPassword() : "Customer@123";
        if (rawPassword.length() < 6) {
            throw new BusinessException("Password must be at least 6 characters.");
        }

        Role role = roleRepository.findByName(RoleName.ROLE_CUSTOMER)
                .orElseGet(() -> roleRepository.save(new Role(RoleName.ROLE_CUSTOMER, "Customer role")));

        User user = new User();
        user.setFullName(dto.getFullName().trim());
        user.setEmail(email);
        user.setPhone(dto.getPhone().trim());
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRole(role);
        user.setStatus(dto.getStatus() != null ? dto.getStatus() : AccountStatus.ACTIVE);
        user = userRepository.save(user);

        Customer customer = new Customer();
        customer.setUser(user);
        customer.setCustomerCode(ReferenceCodeGenerator.generateUnique("CUS", user.getId()));
        customer.setAddress(dto.getAddress());
        customer.setCity(dto.getCity());
        customer.setState(dto.getState());
        customer.setPincode(dto.getPincode());
        customer.setRegistrationDate(LocalDate.now());
        return customerRepository.save(customer);
    }

    @Override
    @Transactional
    public Customer updateCustomer(Long id, CustomerFormDto dto) {
        Customer customer = findById(id);
        User user = customer.getUser();
        String newEmail = dto.getEmail().trim().toLowerCase();
        if (!user.getEmail().equalsIgnoreCase(newEmail) && userRepository.existsByEmailIgnoreCase(newEmail)) {
            throw new DuplicateResourceException("Email already in use: " + newEmail);
        }
        user.setFullName(dto.getFullName().trim());
        user.setEmail(newEmail);
        user.setPhone(dto.getPhone().trim());
        if (dto.getStatus() != null) {
            user.setStatus(dto.getStatus());
        }
        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            if (dto.getPassword().length() < 6) {
                throw new BusinessException("Password must be at least 6 characters.");
            }
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
        userRepository.save(user);

        customer.setAddress(dto.getAddress());
        customer.setCity(dto.getCity());
        customer.setState(dto.getState());
        customer.setPincode(dto.getPincode());
        return customerRepository.save(customer);
    }

    @Override
    @Transactional
    public void toggleStatus(Long id, AccountStatus status) {
        Customer customer = findById(id);
        customer.getUser().setStatus(status);
        userRepository.save(customer.getUser());
    }

    @Override
    @Transactional
    public void deleteCustomer(Long id) {
        Customer customer = findById(id);
        if (vehicleRepository.countByCustomer_Id(id) > 0
                || appointmentRepository.countByCustomer_Id(id) > 0
                || serviceJobRepository.countByCustomer_Id(id) > 0) {
            throw new BusinessException("Cannot delete customer with existing vehicles, appointments, or service history. Deactivate the account instead.");
        }
        User user = customer.getUser();
        customerRepository.delete(customer);
        userRepository.delete(user);
    }
}
