package com.vehicle.servicecenter.repository;

import com.vehicle.servicecenter.entity.Role;
import com.vehicle.servicecenter.enums.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(RoleName name);
}
