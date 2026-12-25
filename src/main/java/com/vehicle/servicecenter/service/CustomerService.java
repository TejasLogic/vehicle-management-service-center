package com.vehicle.servicecenter.service;

import com.vehicle.servicecenter.dto.CustomerFormDto;
import com.vehicle.servicecenter.entity.Customer;
import com.vehicle.servicecenter.enums.AccountStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface CustomerService {
    Page<Customer> searchCustomers(String search, AccountStatus status, String city, Pageable pageable);
    List<Customer> findAll();
    List<String> getDistinctCities();
    Customer findById(Long id);
    Customer createCustomer(CustomerFormDto dto);
    Customer updateCustomer(Long id, CustomerFormDto dto);
    void toggleStatus(Long id, AccountStatus status);
    void deleteCustomer(Long id);
}
