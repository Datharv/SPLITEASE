package com.splitease.enums;

/**
 * Enum representing different ways to split an expense among participants.
 */
public enum SplitType {
    /**
     * Split equally among all participants
     */
    EQUAL,
    
    /**
     * Split with exact amounts specified for each participant
     */
    EXACT,
    
    /**
     * Split based on percentage shares (must sum to 100%)
     */
    PERCENTAGE
}
