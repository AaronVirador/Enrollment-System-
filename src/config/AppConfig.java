package config;

public final class AppConfig {
    private AppConfig() {}

    /** false = no MySQL needed; the 4 test accounts are kept in memory. Set true for the real database. */
    public static final boolean USE_DATABASE = false;

    public static final String DB_URL =
        "jdbc:mysql://localhost:3306/enrollment_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Manila";
    public static final String DB_USER = "enroll_app";
    public static final String DB_PASSWORD = "Llabres_Aaron123";

    public static final int PORT = 8080;
    public static final int THREADS = 20;   // how many requests can run at once
}
