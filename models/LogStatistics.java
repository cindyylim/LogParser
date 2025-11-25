package models;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;
import models.LogLevel;
import models.LogEntry;

public class LogStatistics {
    private int totalLines;
    private int parsedLines;
    private int unparsedLines;
    private Map<LogLevel, Integer> levelCounts;
    private Map<String, Integer> componentCounts;
    private Map<String, Integer> errorMessages;
    private LocalDateTime firstTimestamp;
    private LocalDateTime lastTimestamp;
    private List<LogEntry> errors;
    private Map<String, Integer> httpStatusCounts;

    public LogStatistics() {
        this.levelCounts = new HashMap<>();
        this.componentCounts = new HashMap<>();
        this.errorMessages = new HashMap<>();
        this.errors = new ArrayList<>();
        this.httpStatusCounts = new HashMap<>();
    }

    public void addEntry(LogEntry entry) {
        totalLines++;
        
        if (entry.getLevel() != null) {
            parsedLines++;
            levelCounts.merge(entry.getLevel(), 1, Integer::sum);
        } else {
            unparsedLines++;
        }

        if (entry.getComponent() != null && !entry.getComponent().isEmpty()) {
            componentCounts.merge(entry.getComponent(), 1, Integer::sum);
        }

        if (entry.getTimestamp() != null) {
            if (firstTimestamp == null || entry.getTimestamp().isBefore(firstTimestamp)) {
                firstTimestamp = entry.getTimestamp();
            }
            if (lastTimestamp == null || entry.getTimestamp().isAfter(lastTimestamp)) {
                lastTimestamp = entry.getTimestamp();
            }
        }

        if (entry.getLevel() == LogLevel.ERROR || entry.getLevel() == LogLevel.FATAL) {
            errors.add(entry);
            if (entry.getMessage() != null) {
                String shortMsg = entry.getMessage().substring(
                    0, Math.min(100, entry.getMessage().length()));
                errorMessages.merge(shortMsg, 1, Integer::sum);
            }
        }

        // HTTP status codes
        if (entry.getMetadata().containsKey("status")) {
            httpStatusCounts.merge(entry.getMetadata().get("status"), 1, Integer::sum);
        }
    }

    public void printReport() {
        System.out.println("\n╔════════════════════════════════════════════╗");
        System.out.println("║         Log Analysis Report                ║");
        System.out.println("╚════════════════════════════════════════════╝\n");

        System.out.println("Overall Statistics:");
        System.out.println("─────────────────────────────────────────────");
        System.out.println("Total Lines: " + totalLines);
        System.out.println("Parsed Lines: " + parsedLines);
        System.out.println("Unparsed Lines: " + unparsedLines);
        
        if (firstTimestamp != null && lastTimestamp != null) {
            System.out.println("Time Range: " + 
                firstTimestamp.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) +
                " to " +
                lastTimestamp.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        }

        if (!levelCounts.isEmpty()) {
            System.out.println("\nLog Levels:");
            System.out.println("─────────────────────────────────────────────");
            levelCounts.entrySet().stream()
                .sorted(Map.Entry.<LogLevel, Integer>comparingByValue().reversed())
                .forEach(entry -> {
                    double percentage = (entry.getValue() * 100.0) / parsedLines;
                    System.out.println(String.format("  %-8s: %5d (%.1f%%)", 
                        entry.getKey(), entry.getValue(), percentage));
                });
        }

        if (!componentCounts.isEmpty()) {
            System.out.println("\nTop Components:");
            System.out.println("─────────────────────────────────────────────");
            componentCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(10)
                .forEach(entry -> 
                    System.out.println(String.format("  %-20s: %5d", 
                        entry.getKey(), entry.getValue())));
        }

        if (!httpStatusCounts.isEmpty()) {
            System.out.println("\nHTTP Status Codes:");
            System.out.println("─────────────────────────────────────────────");
            httpStatusCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .forEach(entry -> 
                    System.out.println(String.format("  %s: %d", 
                        entry.getKey(), entry.getValue())));
        }

        if (!errors.isEmpty()) {
            System.out.println("\nError Summary:");
            System.out.println("─────────────────────────────────────────────");
            System.out.println("Total Errors: " + errors.size());
            
            System.out.println("\nMost Common Error Messages:");
            errorMessages.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(5)
                .forEach(entry -> 
                    System.out.println(String.format("  [%dx] %s", 
                        entry.getValue(), entry.getKey())));
        }
    }

    public List<LogEntry> getErrors() {
        return errors;
    }

    public int getTotalLines() {
        return totalLines;
    }
}

