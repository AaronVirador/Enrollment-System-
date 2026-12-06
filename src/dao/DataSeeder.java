package dao;

import model.Role;

import java.sql.SQLException;

/** Creates test accounts the first time the program runs. */
public final class DataSeeder {
    private DataSeeder() {}

    public static void run() throws SQLException {
        if (!config.AppConfig.USE_DATABASE) return; // in-memory accounts are used instead
        UserDao users = new UserDao();
        if (users.count() > 0) return;

        users.create("admin", "admin123", "School Administrator", Role.ADMIN);
        users.create("adviser1", "adviser123", "Adviser One", Role.ADVISER);
        users.create("registrar", "registrar123", "School Registrar", Role.REGISTRAR);
        users.create("enrollee1", "enrollee123", "Test Enrollee", Role.ENROLLEE);

        System.out.println("Test accounts created. Change these passwords before real use.");
    }
}
