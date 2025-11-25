package models;
import models.LogEntry;

public interface LogPattern {
    boolean matches(String line);
    LogEntry parse(String line, int lineNumber);
    String getPatternName();
}