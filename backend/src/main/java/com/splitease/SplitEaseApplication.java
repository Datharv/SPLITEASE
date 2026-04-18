package com.splitease;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main application class for SplitEase - Expense Splitting Application
 * 
 * A production-ready expense sharing system where users can:
 * - Create groups (friends, family, trips)
 * - Add expenses with multiple split types (equal, exact, percentage)
 * - Track balances with optimized debt simplification
 * - Settle payments easily
 */
@SpringBootApplication
public class SplitEaseApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(SplitEaseApplication.class, args);
    }
}
