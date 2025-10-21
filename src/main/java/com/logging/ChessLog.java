package com.logging;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

public class ChessLog {
    private static final String ANSI_RESET = "\u001B[0m";
    private static final String ANSI_RED = "\u001B[31m";
    private static final String ANSI_YELLOW = "\u001B[33m";
    private static final String ANSI_BLUE = "\u001B[34m";
    private static final String ANSI_GREEN = "\u001B[32m";
    
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");
    private static final Map<Class<?>, ChessLog> loggers = new ConcurrentHashMap<>();
    
    private final String tag;
    private LogLevel minLevel = LogLevel.DEBUG; // Có thể thay đổi để filter logs

    public enum LogLevel {
        DEBUG(0, "Debug", ANSI_BLUE),
        INFO(1, "Info", ANSI_GREEN),
        WARNING(2, "Warning", ANSI_YELLOW),
        ERROR(3, "Error", ANSI_RED);

        private final int priority;
        private final String label;
        private final String color;

        LogLevel(int priority, String label, String color) {
            this.priority = priority;
            this.label = label;
            this.color = color;
        }

        public int getPriority() {
            return priority;
        }

        public String getLabel() {
            return label;
        }

        public String getColor() {
            return color;
        }
    }

    public static ChessLog getLogger(Class<?> cls) {
        Objects.requireNonNull(cls, "cls must not be null");
        return loggers.computeIfAbsent(cls, ChessLog::new);
    }

    private ChessLog(Class<?> cls) {
        this.tag = cls.getSimpleName();
    }

    /**
     * Set minimum log level to display
     */
    public void setMinLevel(LogLevel level) {
        this.minLevel = level;
    }

    public void logError(String message) {
        log(LogLevel.ERROR, message, null);
    }

    public void logError(String message, Throwable throwable) {
        log(LogLevel.ERROR, message, throwable);
    }

    public void logInfo(String message) {
        log(LogLevel.INFO, message, null);
    }

    public void logDebug(String message) {
        log(LogLevel.DEBUG, message, null);
    }

    public void logWarning(String message) {
        log(LogLevel.WARNING, message, null);
    }

    /**
     * Core logging method
     */
    private void log(LogLevel level, String message, Throwable throwable) {
        // Filter by minimum level
        if (level.getPriority() < minLevel.getPriority()) {
            return;
        }

        String timestamp = LocalDateTime.now().format(TIME_FORMATTER);
        String formattedMessage = formatMessage(level, timestamp, message);

        // Output to appropriate stream
        if (level == LogLevel.ERROR) {
            System.err.println(formattedMessage);
            if (throwable != null) {
                throwable.printStackTrace(System.err);
            }
        } else {
            System.out.println(formattedMessage);
        }
    }

    /**
     * Format log message with color (if supported)
     */
    private String formatMessage(LogLevel level, String timestamp, String message) {
        // Check if color is supported (optional - can be made configurable)
        boolean useColor = System.console() != null || isIDEConsole();
        
        if (useColor) {
            return String.format("%s[%s]%s [%s] [%s%s%s]: %s",
                    ANSI_BLUE, tag, ANSI_RESET,
                    timestamp,
                    level.getColor(), level.getLabel(), ANSI_RESET,
                    message);
        } else {
            return String.format("[%s] [%s] [%s]: %s",
                    tag, timestamp, level.getLabel(), message);
        }
    }

    /**
     * Check if running in IDE console (IntelliJ, Eclipse, etc.)
     */
    private boolean isIDEConsole() {
        String classPath = System.getProperty("java.class.path");
        return classPath != null && 
               (classPath.contains("idea") || classPath.contains("eclipse"));
    }

    /**
     * Formatted logging with parameters (like String.format)
     */
    public void logDebugf(String format, Object... args) {
        logDebug(String.format(format, args));
    }

    public void logInfof(String format, Object... args) {
        logInfo(String.format(format, args));
    }

    public void logWarningf(String format, Object... args) {
        logWarning(String.format(format, args));
    }

    public void logErrorf(String format, Object... args) {
        logError(String.format(format, args));
    }

    /**
     * Log with custom tag prefix
     */
    public void logWithPrefix(LogLevel level, String prefix, String message) {
        log(level, "[" + prefix + "] " + message, null);
    }

    /**
     * Measure and log execution time
     */
    public void logExecutionTime(String operationName, Runnable operation) {
        long startTime = System.nanoTime();
        try {
            operation.run();
        } finally {
            long duration = System.nanoTime() - startTime;
            logDebugf("%s took %.2f ms", operationName, duration / 1_000_000.0);
        }
    }

    /**
     * Clear all cached loggers (for testing)
     */
    public static void clearLoggers() {
        loggers.clear();
    }
}