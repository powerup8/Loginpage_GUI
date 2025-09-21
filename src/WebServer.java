import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executors;
import java.net.URLDecoder;

/**
 * A simple Java web server with a MySQL database for secure login and registration,
 * with added functionality for saving book entries.
 */
public class WebServer {

    // Database connection details
    private static final String DB_URL = "jdbc:mysql://localhost:3306/my_digital_tome?useSSL=false&allowPublicKeyRetrieval=true";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";

    /**
     * Hashes the provided plain-text password using SHA-256.
     * @param password The password string.
     * @return The Base64-encoded SHA-256 hash.
     */
    private static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encodedhash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(encodedhash);
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Creates the 'users' table in the MySQL database if it doesn't already exist.
     */
    private static void createUsersTable() {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             Statement stmt = conn.createStatement()) {

            String sql = "CREATE TABLE IF NOT EXISTS users (" +
                         "id INT PRIMARY KEY AUTO_INCREMENT," +
                         "username VARCHAR(255) NOT NULL UNIQUE," +
                         "password_hash VARCHAR(255) NOT NULL)";
            stmt.execute(sql);
            System.out.println("User table created or already exists.");
        } catch (SQLException e) {
            System.err.println("Error creating users table: " + e.getMessage());
        }
    }

    /**
     * Creates the 'books' table in the MySQL database if it doesn't already exist.
     */
    private static void createBooksTable() {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             Statement stmt = conn.createStatement()) {

            String sql = "CREATE TABLE IF NOT EXISTS books (" +
                         "id INT PRIMARY KEY AUTO_INCREMENT," +
                         "title VARCHAR(255) NOT NULL," +
                         "content TEXT NOT NULL)";
            stmt.execute(sql);
            System.out.println("Books table created or already exists.");
        } catch (SQLException e) {
            System.err.println("Error creating books table: " + e.getMessage());
        }
    }

    /**
     * Handles the user registration request by inserting a new user into the database.
     */
    static class RegisterHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            Map<String, String> query = parseQuery(exchange.getRequestURI().getQuery());
            String username = query.get("username");
            String password = query.get("password");

            if (username == null || password == null || username.isEmpty() || password.isEmpty()) {
                sendResponse(exchange, 400, "Username and password are required.");
                return;
            }

            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
                String checkSql = "SELECT count(*) FROM users WHERE username = ?";
                try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                    checkStmt.setString(1, username);
                    ResultSet rs = checkStmt.executeQuery();
                    if (rs.next() && rs.getInt(1) > 0) {
                        sendResponse(exchange, 409, "Username already exists. Please choose another.");
                        return;
                    }
                }

                String hashedPassword = hashPassword(password);
                String insertSql = "INSERT INTO users(username, password_hash) VALUES(?, ?)";
                try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                    insertStmt.setString(1, username);
                    insertStmt.setString(2, hashedPassword);
                    insertStmt.executeUpdate();
                    sendResponse(exchange, 201, "Registration successful!");
                }
            } catch (SQLException e) {
                System.err.println(e.getMessage());
                sendResponse(exchange, 500, "Database error during registration.");
            }
        }
    }

    /**
     * Handles the user login request by checking credentials against the database.
     */
    static class LoginHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            Map<String, String> query = parseQuery(exchange.getRequestURI().getQuery());
            String username = query.get("username");
            String password = query.get("password");

            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
                String sql = "SELECT password_hash FROM users WHERE username = ?";
                try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                    stmt.setString(1, username);
                    ResultSet rs = stmt.executeQuery();

                    if (rs.next()) {
                        String storedHashedPassword = rs.getString("password_hash");
                        String hashedPasswordInput = hashPassword(password);

                        if (hashedPasswordInput.equals(storedHashedPassword)) {
                            sendResponse(exchange, 200, "Login successful!");
                        } else {
                            sendResponse(exchange, 401, "Invalid username or password.");
                        }
                    } else {
                        sendResponse(exchange, 401, "Invalid username or password.");
                    }
                }
            } catch (SQLException e) {
                System.err.println(e.getMessage());
                sendResponse(exchange, 500, "Database error during login.");
            }
        }
    }

    /**
     * Handles saving a new book entry to the database.
     */
    static class SaveBookHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, "Method Not Allowed");
                return;
            }

            InputStream requestBody = exchange.getRequestBody();
            String body = new String(requestBody.readAllBytes(), StandardCharsets.UTF_8);
            Map<String, String> formData = parseQuery(body);
            String title = formData.get("title");
            String content = formData.get("content");

            if (title == null || content == null || title.isEmpty() || content.isEmpty()) {
                sendResponse(exchange, 400, "Title and content are required.");
                return;
            }

            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
                String insertSql = "INSERT INTO books(title, content) VALUES(?, ?)";
                try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                    insertStmt.setString(1, title);
                    insertStmt.setString(2, content);
                    insertStmt.executeUpdate();
                    sendResponse(exchange, 201, "Book entry saved successfully!");
                }
            } catch (SQLException e) {
                System.err.println(e.getMessage());
                sendResponse(exchange, 500, "Database error during saving book entry.");
            }
        }
    }

    private static Map<String, String> parseQuery(String query) {
        Map<String, String> result = new HashMap<>();
        if (query == null) return result;
        for (String param : query.split("&")) {
            String[] entry = param.split("=");
            if (entry.length > 1) {
                try {
                    result.put(URLDecoder.decode(entry[0], "UTF-8"), URLDecoder.decode(entry[1], "UTF-8"));
                } catch (Exception e) {
                    result.put(entry[0], entry[1]);
                }
            } else {
                result.put(entry[0], "");
            }
        }
        return result;
    }

    private static void sendResponse(HttpExchange exchange, int statusCode, String response) throws IOException {
        exchange.sendResponseHeaders(statusCode, response.length());
        OutputStream os = exchange.getResponseBody();
        os.write(response.getBytes());
        os.close();
    }

    public static void main(String[] args) throws IOException {
        createUsersTable();
        createBooksTable();

        HttpServer server = HttpServer.create(new InetSocketAddress(8000), 0);
        server.createContext("/login", new LoginHandler());
        server.createContext("/register", new RegisterHandler());
        server.createContext("/save", new SaveBookHandler());

        server.setExecutor(Executors.newFixedThreadPool(10));
        server.start();

        System.out.println("Server is running on port 8000...");
        System.out.println("Database connection established with MySQL.");
    }
}

