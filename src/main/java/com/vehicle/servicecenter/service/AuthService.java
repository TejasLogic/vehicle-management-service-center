package com.vehicle.servicecenter.service;

import com.vehicle.servicecenter.dto.PasswordChangeDto;
import com.vehicle.servicecenter.dto.ProfileUpdateDto;
import com.vehicle.servicecenter.dto.RegisterCustomerDto;
import com.vehicle.servicecenter.entity.Customer;
import com.vehicle.servicecenter.entity.User;

public interface AuthService {
    Customer registerCustomer(RegisterCustomerDto dto);
    User updateProfile(User user, ProfileUpdateDto dto);
    void changePassword(User user, PasswordChangeDto dto);
}
