package com.intelligentvmplacement.service;

import com.intelligentvmplacement.persistence.DatabaseConfig;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public final class OneTimeUserCleanup {

    private static final String CONFIRMATION_VARIABLE = "INTELLIGENT_VM_CONFIRM_USER_CLEANUP";
    private static final String REQUIRED_CONFIRMATION = "DELETE_NON_ADMIN_USERS";

    private OneTimeUserCleanup() {
    }

    public static void main(String[] args) throws SQLException {
        if (!REQUIRED_CONFIRMATION.equals(System.getenv(CONFIRMATION_VARIABLE))) {
            throw new IllegalStateException("Set " + CONFIRMATION_VARIABLE + "=" + REQUIRED_CONFIRMATION
                    + " to confirm deletion of non-admin accounts and their requests.");
        }

        try (Connection connection = DatabaseConfig.load().openConnection()) {
            connection.setAutoCommit(false);
            try {
                int requestsDeleted;
                try (PreparedStatement statement = connection.prepareStatement(
                        "DELETE FROM vm_requests WHERE user_id IN (SELECT id FROM users WHERE UPPER(role) <> 'ADMIN')")) {
                    requestsDeleted = statement.executeUpdate();
                }

                int usersDeleted;
                try (PreparedStatement statement = connection.prepareStatement(
                        "DELETE FROM users WHERE UPPER(role) <> 'ADMIN'")) {
                    usersDeleted = statement.executeUpdate();
                }

                connection.commit();
                System.out.println("Removed " + usersDeleted + " non-admin account(s) and "
                        + requestsDeleted + " associated request(s). Admin accounts were preserved.");
            } catch (SQLException ex) {
                connection.rollback();
                throw ex;
            }
        }
    }
}
