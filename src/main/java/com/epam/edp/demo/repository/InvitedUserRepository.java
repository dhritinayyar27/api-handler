package com.epam.edp.demo.repository;

import com.epam.edp.demo.entity.InvitedUser;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for managing invited users (users who haven't registered yet).
 * All emails are stored and searched in lowercase for consistency.
 */
public interface InvitedUserRepository extends MongoRepository<InvitedUser, String> {

    // Find by lowercase email
    Optional<InvitedUser> findByEmail(String email);

    // Check if email exists (emails stored in lowercase)
    boolean existsByEmail(String email);

    // Delete by email
    void deleteByEmail(String email);

    // Find by invitation token
    Optional<InvitedUser> findByInvitationToken(String invitationToken);

    // Find all by role
    List<InvitedUser> findByRole(String role);
}

