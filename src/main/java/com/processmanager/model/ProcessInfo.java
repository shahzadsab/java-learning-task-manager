package main.java.com.processmanager.model;

import java.util.Objects;

public record ProcessInfo(
        long pid,
        String name,
        String command,
        String user,
        double cpuUsage,
        long memoryBytes,
        String state) implements Comparable<ProcessInfo> {

    public ProcessInfo {
        Objects.requireNonNull(name, "Process name cannot be null");
        Objects.requireNonNull(user, "Process user cannot be null");

        if (pid < 0) {
            throw new IllegalArgumentException("PID must be greater than 0");
        }
        if (cpuUsage < 0 || cpuUsage > 100) {
            throw new IllegalArgumentException("CPU useage must be between 0 and 100");
        }
        if (memoryBytes < 0) {
            throw new IllegalArgumentException("Memory bytes must be greater than 0");
        }
    }

    public String getFormattedMemory() {
        if (memoryBytes < 1024) {
            return memoryBytes + " B";
        } else if (memoryBytes < 1024 * 1024) {
            return String.format("%.1f KB", memoryBytes / 1024.0);
        } else if (memoryBytes < 1024 * 1024 * 1024) {
            return String.format("%.1f MB", memoryBytes / (1024.0 * 1024.0));
        } else {
            return String.format("%.1f GB", memoryBytes / (1024.0 * 1024.0 * 1024.0));
        }
    }

    public String getFormattedCpu() {
        return String.format("%.1f%%", cpuUsage);
    }

    @Override
    public int compareTo(ProcessInfo other) {
        return Long.compare(this.pid, other.pid);
    }
}