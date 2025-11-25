package models;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import models.LogLevel;
import models.LogEntry;
import models.LogPattern;

public class StandardLogPattern implements LogPattern {
    // Pattern: 2024-01-15 10:30:45 [INFO] ComponentName: Message
    private static final Pattern PATTERN = Pattern.compile(
        "^(\\d{4}-\\d{2}-\\d{2}\\s+\\d{2}:\\d{2}:\\d{2})(?:[,\\.]\\d{3})?\\s+" +
        "\\[?(TRACE|DEBUG|INFO|WARN|WARNING|ERROR|FATAL)\\]?\\s+" +
        "(?:\\[?([\\w\\.\\-]+)\\]?[:\\s]+)?" +
        "(.*)$"
    );

    @Override
    public boolean matches(String line) {
        return PATTERN.matcher(line).find();
    }

    @Override
    public LogEntry parse(String line, int lineNumber) {
        Matcher matcher = PATTERN.matcher(line);
        LogEntry entry = new LogEntry(lineNumber, line);

        if (matcher.find()) {
            try {
                String timestampStr = matcher.group(1);
                entry.setTimestamp(LocalDateTime.parse(timestampStr, 
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            } catch (DateTimeParseException e) {
                // Keep null timestamp if parse fails
            }

            entry.setLevel(LogLevel.fromString(matcher.group(2)));
            entry.setComponent(matcher.group(3));
            entry.setMessage(matcher.group(4));
        }

        return entry;
    }

    @Override
    public String getPatternName() {
        return "Standard Log Format";
    }
}
