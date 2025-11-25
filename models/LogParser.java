package models;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class LogParser {
    private List<LogPattern> patterns;
    private LogStatistics statistics;
    private List<LogEntry> entries;

    public LogParser() {
        this.patterns = new ArrayList<>();
        this.statistics = new LogStatistics();
        this.entries = new ArrayList<>();
        
        // Register default patterns
        registerPattern(new StandardLogPattern());
        registerPattern(new ApacheLogPattern());
        registerPattern(new JsonLogPattern());
    }

    public void registerPattern(LogPattern pattern) {
        patterns.add(pattern);
    }

    public void parseFile(String filename) throws IOException {
        System.out.println("Parsing log file: " + filename);
        System.out.println("─────────────────────────────────────────────\n");

        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                parseLine(line, lineNumber);
            }
        }

        System.out.println("✓ Parsing complete!");
    }

    public void parseString(String content) {
        String[] lines = content.split("\n");
        for (int i = 0; i < lines.length; i++) {
            parseLine(lines[i], i + 1);
        }
    }

    private void parseLine(String line, int lineNumber) {
        if (line == null || line.trim().isEmpty()) {
            return;
        }

        LogEntry entry = null;

        // Try each pattern
        for (LogPattern pattern : patterns) {
            if (pattern.matches(line)) {
                entry = pattern.parse(line, lineNumber);
                break;
            }
        }

        // If no pattern matched, create unparsed entry
        if (entry == null) {
            entry = new LogEntry(lineNumber, line);
            entry.setMessage(line);
        }

        entries.add(entry);
        statistics.addEntry(entry);
    }

    public List<LogEntry> getEntries() {
        return entries;
    }

    public List<LogEntry> filterByLevel(LogLevel level) {
        return entries.stream()
            .filter(e -> e.getLevel() == level)
            .collect(Collectors.toList());
    }

    public List<LogEntry> filterByComponent(String component) {
        return entries.stream()
            .filter(e -> component.equals(e.getComponent()))
            .collect(Collectors.toList());
    }

    public List<LogEntry> searchByKeyword(String keyword) {
        String lower = keyword.toLowerCase();
        return entries.stream()
            .filter(e -> e.getFullLine().toLowerCase().contains(lower))
            .collect(Collectors.toList());
    }

    public List<LogEntry> filterByTimeRange(LocalDateTime start, LocalDateTime end) {
        return entries.stream()
            .filter(e -> e.getTimestamp() != null)
            .filter(e -> !e.getTimestamp().isBefore(start) && 
                        !e.getTimestamp().isAfter(end))
            .collect(Collectors.toList());
    }

    public LogStatistics getStatistics() {
        return statistics;
    }

    public void printEntries(List<LogEntry> entriesToPrint, int limit) {
        entriesToPrint.stream()
            .limit(limit)
            .forEach(System.out::println);
        
        if (entriesToPrint.size() > limit) {
            System.out.println("... (" + (entriesToPrint.size() - limit) + " more entries)");
        }
    }
}