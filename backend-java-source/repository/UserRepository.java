package com.vehicle.servicecenter.repository;

import com.vehicle.servicecenter.entity.User;
import com.vehicle.servicecenter.enums.AccountStatus;
import com.vehicle.servicecenter.enums.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    List<User> findByRole_Name(RoleName roleName);
    long countByRole_NameAndStatus(RoleName roleName, AccountStatus status);
}
