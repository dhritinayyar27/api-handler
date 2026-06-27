package com.epam.edp.demo.repository;

import com.epam.edp.demo.entity.User;
import com.epam.edp.demo.entity.enums.AccountStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends MongoRepository<User, String> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    /**
     * Find all users by role with pagination.
     */
    Page<User> findByRole(String role, Pageable pageable);

    /**
     * Find all users by role and status with pagination.
     */
    Page<User> findByRoleAndAccountStatus(String role, AccountStatus status, Pageable pageable);

    /**
     * Find all users by role excluding a specific status (e.g., exclude ARCHIVED).
     */
    Page<User> findByRoleAndAccountStatusNot(String role, AccountStatus status, Pageable pageable);

    /**
     * Find all users by role and list of statuses with pagination.
     */
    Page<User> findByRoleAndAccountStatusIn(String role, List<AccountStatus> statuses, Pageable pageable);

    /**
     * Count users by role and status.
     */
    long countByRoleAndAccountStatus(String role, AccountStatus status);

    /**
     * Count all users by role.
     */
    long countByRole(String role);
}
