package models;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

public class LogEntry {
    private LocalDateTime timestamp;
    private LogLevel level;
    private String component;
    private String message;
    private String fullLine;
    private int lineNumber;
    private Map<String, String> metadata;

    public LogEntry(int lineNumber, String fullLine) {
        this.lineNumber = lineNumber;
        this.fullLine = fullLine;
        this.metadata = new HashMap<>();
    }

    // Getters and Setters
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
    
    public LogLevel getLevel() { return level; }
    public void setLevel(LogLevel level) { this.level = level; }
    
    public String getComponent() { return component; }
    public void setComponent(String component) { this.component = component; }
    
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    
    public String getFullLine() { return fullLine; }
    public int getLineNumber() { return lineNumber; }
    
    public Map<String, String> getMetadata() { return metadata; }
    public void addMetadata(String key, String value) { metadata.put(key, value); }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("[Line %d] ", lineNumber));
        if (timestamp != null) {
            sb.append(timestamp.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            sb.append(" ");
        }
        if (level != null) {
            sb.append(String.format("[%s] ", level));
        }
        if (component != null && !component.isEmpty()) {
            sb.append(String.format("<%s> ", component));
        }
        sb.append(message != null ? message : fullLine);
        return sb.toString();
    }
}
