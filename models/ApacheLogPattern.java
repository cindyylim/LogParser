package models;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import models.LogLevel;
import models.LogEntry;
import models.LogPattern;

public class ApacheLogPattern implements LogPattern {
    // Pattern: 127.0.0.1 - - [15/Jan/2024:10:30:45 +0000] "GET /api/users HTTP/1.1" 200 1234
    private static final Pattern PATTERN = Pattern.compile(
        "^([\\d\\.]+)\\s+" +                                    // IP address
        "([\\w\\-]+)\\s+" +                                     // Client identity
        "([\\w\\-]+)\\s+" +                                     // User
        "\\[([^\\]]+)\\]\\s+" +                                 // Timestamp
        "\"([A-Z]+)\\s+([^\\s]+)\\s+([^\"]+)\"\\s+" +          // Request
        "(\\d{3})\\s+" +                                        // Status code
        "(\\d+|-)"                                              // Size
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
            entry.addMetadata("ip", matcher.group(1));
            entry.addMetadata("method", matcher.group(5));
            entry.addMetadata("path", matcher.group(6));
            entry.addMetadata("protocol", matcher.group(7));
            
            String statusCode = matcher.group(8);
            entry.addMetadata("status", statusCode);
            
            // Determine log level based on status code
            int status = Integer.parseInt(statusCode);
            if (status >= 500) {
                entry.setLevel(LogLevel.ERROR);
            } else if (status >= 400) {
                entry.setLevel(LogLevel.WARN);
            } else {
                entry.setLevel(LogLevel.INFO);
            }
            
            entry.setComponent("HTTP");
            entry.setMessage(String.format("%s %s - Status: %s", 
                matcher.group(5), matcher.group(6), statusCode));
        }

        return entry;
    }

    @Override
    public String getPatternName() {
        return "Apache/Nginx Log Format";
    }
}
