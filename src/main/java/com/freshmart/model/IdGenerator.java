package com.freshmart.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Locale;

public final class IdGenerator {

    private IdGenerator() {
    }

    // Generate an ID using a database transaction.
    public static String generateId(IdType type)
            throws SQLException {

        if (type == null) {
            throw new IllegalArgumentException(
                    "ID type is required.");
        }

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                String updateSql = """
                        UPDATE id_sequences
                        SET `last_value` = `last_value` + 1
                        WHERE sequence_name = ?
                        """;

                try (PreparedStatement statement =
                             connection.prepareStatement(
                                     updateSql)) {

                    statement.setString(1, type.name());

                    if (statement.executeUpdate() != 1) {
                        throw new SQLException(
                                "ID sequence not found.");
                    }
                }

                String selectSql = """
                        SELECT `last_value`
                        FROM id_sequences
                        WHERE sequence_name = ?
                        """;

                long nextValue;

                try (PreparedStatement statement =
                             connection.prepareStatement(
                                     selectSql)) {

                    statement.setString(1, type.name());

                    try (ResultSet result =
                                 statement.executeQuery()) {

                        if (!result.next()) {
                            throw new SQLException(
                                    "Unable to retrieve ID.");
                        }

                        nextValue = result.getLong(
                                "last_value");
                    }
                }

                String generatedId = String.format(
                        Locale.ROOT,
                        "%s-%04d",
                        type.getPrefix(),
                        nextValue
                );

                if (generatedId.length() > 20) {
                    throw new SQLException(
                            "ID sequence limit exceeded.");
                }

                connection.commit();

                return generatedId;

            } catch (SQLException | RuntimeException e) {

                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }

                throw e;
            }
        }
    }
}