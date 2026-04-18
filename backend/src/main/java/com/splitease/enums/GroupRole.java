package com.splitease.enums;

/**
 * Enum representing roles within a group for access control.
 */
public enum GroupRole {
    /**
     * Admin can manage group settings, add/remove members, delete expenses
     */
    ADMIN,
    
    /**
     * Regular member can add expenses and view group information
     */
    MEMBER
}
