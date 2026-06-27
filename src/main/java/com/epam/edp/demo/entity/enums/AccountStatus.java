package com.epam.edp.demo.entity.enums;

/**
 * Represents the status of a user account in the system.
 *
 * State transitions:
 * - INVITED → ACTIVE (when user accepts invitation and registers)
 * - ACTIVE ↔ BLOCKED (Admin can block/unblock)
 * - ACTIVE → ARCHIVED (Admin archives, cannot be restored)
 * - BLOCKED → ARCHIVED (Admin archives blocked user)
 */
public enum AccountStatus {
    /**
     * User's email is added to the invitation list but user hasn't registered yet.
     * This is the initial state for Travel Agents and Admins invited by an Admin.
     */
    INVITED,

    /**
     * User has registered and can access the system normally.
     */
    ACTIVE,

    /**
     * User is blocked by Admin. Can be unblocked to ACTIVE state.
     */
    BLOCKED,

    /**
     * User is temporarily locked due to failed login attempts.
     * Different from BLOCKED as this is automatic, not Admin-initiated.
     */
    LOCKED,

    /**
     * User is archived/deleted. Cannot be restored from archive.
     * Archived users can be hidden/shown in the dashboard.
     */
    ARCHIVED,

    /**
     * User account is disabled (legacy status).
     */
    DISABLED
}
