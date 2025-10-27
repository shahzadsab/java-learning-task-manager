package main.java.com.processmanager.service;

import main.java.com.processmanager.model.ProcessInfo;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.*;
import java.util.stream.Collectors;

public class MacProcessService implements ProcessService {
    
    @Override
    public List<ProcessInfo> getAllProcesses() {
        try {
            return getMacProcesses();
        } catch (Exception e) {
            throw new RuntimeException("Failed to get process list: " + e.getMessage(), e);
        }
    }
    
    private List<ProcessInfo> getMacProcesses() throws Exception {
        List<ProcessInfo> processes = new ArrayList<>();
        
        // Use ps command with detailed output for macOS
        String[] psCommand = {"ps", "ax", "-o", "pid,user,%cpu,rss,state,command", "-c"};
        Process process = new ProcessBuilder(psCommand).start();
        
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            String line;
            boolean firstLine = true;
            
            while ((line = reader.readLine()) != null) {
                if (firstLine) {
                    firstLine = false; // Skip header
                    continue;
                }
                
                ProcessInfo processInfo = parsePsOutput(line);
                if (processInfo != null) {
                    processes.add(processInfo);
                }
            }
        }
        
        return processes;
    }
    
    private ProcessInfo parsePsOutput(String line) {
        try {
            // Parse "ps ax -o pid,user,%cpu,rss,state,command -c" output
            // Format: PID USER %CPU RSS STATE COMMAND
            String[] parts = line.trim().split("\\s+", 6);
            if (parts.length < 6) return null;
            
            long pid = Long.parseLong(parts[0]);
            String user = parts[1];
            double cpu = Double.parseDouble(parts[2]);
            long rss = Long.parseLong(parts[3]) * 1024; // Convert KB to bytes
            String state = parts[4];
            String command = parts[5];
            String name = extractProcessName(command);
            
            return new ProcessInfo(pid, name, command, user, cpu, rss, state);
            
        } catch (Exception e) {
            return null; // Skip lines that can't be parsed
        }
    }
    
    private String extractProcessName(String command) {
        if (command == null || command.isEmpty()) return "unknown";
        
        // Extract the base name from the command
        String[] parts = command.split("\\s+");
        if (parts.length == 0) return "unknown";
        
        String fullPath = parts[0];
        int lastSlash = fullPath.lastIndexOf('/');
        if (lastSlash >= 0 && lastSlash < fullPath.length() - 1) {
            return fullPath.substring(lastSlash + 1);
        }
        return fullPath;
    }
    
    @Override
    public Optional<ProcessInfo> getProcessById(long pid) {
        return getAllProcesses().stream()
            .filter(p -> p.pid() == pid)
            .findFirst();
    }
    
    @Override
    public boolean killProcess(long pid) {
        try {
            ProcessBuilder pb = new ProcessBuilder("kill", String.valueOf(pid));
            Process process = pb.start();
            return process.waitFor() == 0;
        } catch (Exception e) {
            System.err.println("Error killing process " + pid + ": " + e.getMessage());
            return false;
        }
    }
    
    @Override
    public boolean killProcesses(Set<Long> pids) {
        System.out.println("Attempting to kill processes: " + pids);
        
        return pids.stream()
            .map(this::killProcess)
            .allMatch(result -> result);
    }
    
    // Filtering implementations using Streams
    @Override
    public List<ProcessInfo> getProcessesByName(String name) {
        String lowerName = name.toLowerCase();
        return getAllProcesses().stream()
            .filter(p -> p.name().toLowerCase().contains(lowerName))
            .collect(Collectors.toList());
    }
    
    @Override
    public List<ProcessInfo> getProcessesUsingHighCpu(double threshold) {
        return getAllProcesses().stream()
            .filter(p -> p.cpuUsage() > threshold)
            .collect(Collectors.toList());
    }
    
    @Override
    public List<ProcessInfo> getProcessesUsingHighMemory(long thresholdBytes) {
        return getAllProcesses().stream()
            .filter(p -> p.memoryBytes() > thresholdBytes)
            .collect(Collectors.toList());
    }
    
    // Sorting implementations using Streams
    @Override
    public List<ProcessInfo> getProcessesSortedByPid() {
        return getAllProcesses().stream()
            .sorted(Comparator.comparingLong(ProcessInfo::pid))
            .collect(Collectors.toList());
    }
    
    @Override
    public List<ProcessInfo> getProcessesSortedByCpuUsage() {
        return getAllProcesses().stream()
            .sorted(Comparator.comparingDouble(ProcessInfo::cpuUsage).reversed())
            .collect(Collectors.toList());
    }
    
    @Override
    public List<ProcessInfo> getProcessesSortedByMemoryUsage() {
        return getAllProcesses().stream()
            .sorted(Comparator.comparingLong(ProcessInfo::memoryBytes).reversed())
            .collect(Collectors.toList());
    }
    
    @Override
    public List<ProcessInfo> searchProcesses(String keyword) {
        String lowerKeyword = keyword.toLowerCase();
        return getAllProcesses().stream()
            .filter(p -> p.name().toLowerCase().contains(lowerKeyword) ||
                        p.command().toLowerCase().contains(lowerKeyword) ||
                        p.user().toLowerCase().contains(lowerKeyword))
            .collect(Collectors.toList());
    }
}