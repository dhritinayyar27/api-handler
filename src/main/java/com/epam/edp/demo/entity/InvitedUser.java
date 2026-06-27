package com.epam.edp.demo.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

/**
 * Entity representing an invited user who hasn't registered yet.
 * When a user is invited, their email is stored here until they register.
 * Upon registration, they are moved to the User collection.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "invited_users")
public class InvitedUser {

    @Id
    private String id;

    @Indexed(unique = true)
    private String email;

    /**
     * Role to be assigned upon registration: TRAVEL_AGENT or ADMIN
     */
    private String role;

    /**
     * The admin who sent the invitation
     */
    private String invitedBy;

    /**
     * Token for accepting the invitation (optional, for secure invitation links)
     */
    private String invitationToken;

    /**
     * When the invitation expires
     */
    private Instant expiresAt;

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;
}

