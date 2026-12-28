package com.jobtrack.repository;

import com.jobtrack.entity.User;
import com.jobtrack.entity.enums.AccountStatus;
import com.jobtrack.entity.enums.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {
    Optional<User> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    long countByRole(Role role);
    long countByRoleAndStatus(Role role, AccountStatus status);
    List<User> findByRole(Role role);
    Page<User> findByRole(Role role, Pageable pageable);
}
