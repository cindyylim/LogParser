import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import models.LogParser;
import models.LogEntry;
import models.LogLevel;
import models.LogStatistics;    

public class LogParserDemo {
    public static void main(String[] args) {
        // Sample log content
        String sampleLogs = 
            "2024-01-15 10:30:45 [INFO] Application: Server started on port 8080\n" +
            "2024-01-15 10:30:46 [DEBUG] DatabaseConnection: Connecting to database\n" +
            "2024-01-15 10:30:47 [INFO] DatabaseConnection: Connection established\n" +
            "2024-01-15 10:31:15 [WARN] AuthService: Failed login attempt for user 'admin'\n" +
            "2024-01-15 10:31:20 [INFO] UserController: User 'john.doe' logged in\n" +
            "2024-01-15 10:31:45 [ERROR] PaymentService: Payment processing failed: Insufficient funds\n" +
            "2024-01-15 10:32:00 [INFO] OrderService: Order #12345 created successfully\n" +
            "2024-01-15 10:32:15 [ERROR] EmailService: Failed to send email: SMTP connection timeout\n" +
            "2024-01-15 10:32:30 [WARN] CacheService: Cache miss for key 'user_profile_123'\n" +
            "2024-01-15 10:32:45 [INFO] Application: Health check passed\n" +
            "2024-01-15 10:33:00 [FATAL] DatabaseConnection: Database connection lost\n" +
            "127.0.0.1 - - [15/Jan/2024:10:33:15 +0000] \"GET /api/users HTTP/1.1\" 200 1234\n" +
            "192.168.1.1 - - [15/Jan/2024:10:33:16 +0000] \"POST /api/orders HTTP/1.1\" 201 567\n" +
            "10.0.0.1 - - [15/Jan/2024:10:33:17 +0000] \"GET /api/products HTTP/1.1\" 404 0\n" +
            "127.0.0.1 - - [15/Jan/2024:10:33:18 +0000] \"DELETE /api/users/123 HTTP/1.1\" 500 89\n" +
            "{\"timestamp\":\"2024-01-15T10:33:19\",\"level\":\"INFO\",\"component\":\"APIGateway\",\"message\":\"Request processed successfully\"}\n" +
            "{\"timestamp\":\"2024-01-15T10:33:20\",\"level\":\"ERROR\",\"component\":\"Authentication\",\"message\":\"Token validation failed\"}";

        System.out.println("╔════════════════════════════════════════════╗");
        System.out.println("║      Log Parser and Analyzer Demo         ║");
        System.out.println("╚════════════════════════════════════════════╝\n");

        // Create parser and parse logs
        LogParser parser = new LogParser();
        parser.parseString(sampleLogs);

        // Print statistics
        parser.getStatistics().printReport();

        // Filter examples
        System.out.println("\n\n╔════════════════════════════════════════════╗");
        System.out.println("║            Filtered Results                ║");
        System.out.println("╚════════════════════════════════════════════╝\n");

        System.out.println("ERROR Level Logs:");
        System.out.println("─────────────────────────────────────────────");
        List<LogEntry> errors = parser.filterByLevel(LogLevel.ERROR);
        parser.printEntries(errors, 10);

        System.out.println("\n\nSearching for 'payment':");
        System.out.println("─────────────────────────────────────────────");
        List<LogEntry> paymentLogs = parser.searchByKeyword("payment");
        parser.printEntries(paymentLogs, 10);

        System.out.println("\n\nHTTP Requests:");
        System.out.println("─────────────────────────────────────────────");
        List<LogEntry> httpLogs = parser.filterByComponent("HTTP");
        parser.printEntries(httpLogs, 10);

        System.out.println("\n\nRecent Errors with Details:");
        System.out.println("─────────────────────────────────────────────");
        parser.getStatistics().getErrors().stream()
            .limit(3)
            .forEach(e -> {
                System.out.println("\n" + e);
                if (e.getMetadata() != null && !e.getMetadata().isEmpty()) {
                    e.getMetadata().forEach((k, v) -> 
                        System.out.println("  " + k + ": " + v));
                }
            });

        System.out.println("\n\n✓ Log analysis complete!");
    }
}