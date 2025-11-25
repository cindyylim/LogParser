package models;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import models.LogLevel;
import models.LogEntry;
import models.LogPattern;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Optional;

public class JsonLogPattern implements LogPattern {
    // Pattern: {"timestamp":"2024-01-15T10:30:45","level":"INFO","message":"..."}
    private static final Pattern PATTERN = Pattern.compile(
        "^\\{.*\"level\"\\s*:\\s*\"([^\"]+)\".*\\}$"
    );

    @Override
    public boolean matches(String line) {
        return line.trim().startsWith("{") && line.trim().endsWith("}");
    }

    @Override
    public LogEntry parse(String line, int lineNumber) {
        LogEntry entry = new LogEntry(lineNumber, line);
        
        // Simple JSON parsing for common fields
        extractJsonField(line, "level").ifPresent(
            level -> entry.setLevel(LogLevel.fromString(level)));
        extractJsonField(line, "message").ifPresent(entry::setMessage);
        extractJsonField(line, "component").ifPresent(entry::setComponent);
        extractJsonField(line, "timestamp").ifPresent(ts -> {
            try {
                entry.setTimestamp(LocalDateTime.parse(ts, 
                    DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            } catch (DateTimeParseException e) {
                // Keep null if parse fails
            }
        });

        return entry;
    }

    private Optional<String> extractJsonField(String json, String field) {
        Pattern pattern = Pattern.compile("\"" + field + "\"\\s*:\\s*\"([^\"]+)\"");
        Matcher matcher = pattern.matcher(json);
        if (matcher.find()) {
            return Optional.of(matcher.group(1));
        }
        return Optional.empty();
    }

    @Override
    public String getPatternName() {
        return "JSON Log Format";
    }
}