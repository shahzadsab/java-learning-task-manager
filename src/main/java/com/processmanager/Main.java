package main.java.com.processmanager;

import main.java.com.processmanager.model.ProcessInfo;
import main.java.com.processmanager.service.MacProcessService;
import main.java.com.processmanager.service.ProcessService;
import java.util.*;
import java.util.stream.Collectors;

public class Main {
    private final ProcessService processService;
    private final Scanner scanner;
    
    public Main() {
        this.processService = new MacProcessService();
        this.scanner = new Scanner(System.in);
    }
    
    public static void main(String[] args) {
        System.out.println("=== macOS Process Manager ===");
        System.out.println("Java Version: " + System.getProperty("java.version"));
        System.out.println();
        
        Main app = new Main();
        app.run();
    }
    
    private void run() {
        while (true) {
            displayMenu();
            String choice = scanner.nextLine();
            
            switch (choice) {
                case "1" -> listAllProcesses();
                case "2" -> listProcessesSortedByCpu();
                case "3" -> listProcessesSortedByMemory();
                case "4" -> filterProcessesByName();
                case "5" -> filterProcessesByHighCpu();
                case "6" -> filterProcessesByHighMemory();
                case "7" -> searchProcesses();
                case "8" -> killSingleProcess();
                case "9" -> killMultipleProcesses();
                case "0" -> {
                    System.out.println("Goodbye!");
                    return;
                }
                default -> System.out.println("Invalid choice. Please try again.");
            }
            
            System.out.println(); // Empty line for readability
        }
    }
    
    private void displayMenu() {
        System.out.println("--- Main Menu ---");
        System.out.println("1. List all processes (by PID)");
        System.out.println("2. List processes sorted by CPU usage");
        System.out.println("3. List processes sorted by Memory usage");
        System.out.println("4. Filter processes by name");
        System.out.println("5. Show high CPU usage processes (> 5%)");
        System.out.println("6. Show high Memory usage processes (> 100MB)");
        System.out.println("7. Search processes");
        System.out.println("8. Kill single process");
        System.out.println("9. Kill multiple processes");
        System.out.println("0. Exit");
        System.out.print("Enter your choice: ");
    }
    
    private void listAllProcesses() {
        System.out.println("\n--- All Processes (Sorted by PID) ---");
        List<ProcessInfo> processes = processService.getProcessesSortedByPid();
        displayProcesses(processes);
    }
    
    private void listProcessesSortedByCpu() {
        System.out.println("\n--- Processes Sorted by CPU Usage ---");
        List<ProcessInfo> processes = processService.getProcessesSortedByCpuUsage();
        displayProcesses(processes);
    }
    
    private void listProcessesSortedByMemory() {
        System.out.println("\n--- Processes Sorted by Memory Usage ---");
        List<ProcessInfo> processes = processService.getProcessesSortedByMemoryUsage();
        displayProcesses(processes);
    }
    
    private void filterProcessesByName() {
        System.out.print("\nEnter process name to filter: ");
        String name = scanner.nextLine();
        
        List<ProcessInfo> processes = processService.getProcessesByName(name);
        System.out.println("--- Processes matching name: '" + name + "' ---");
        displayProcesses(processes);
    }
    
    private void filterProcessesByHighCpu() {
        System.out.println("\n--- High CPU Usage Processes (> 5%) ---");
        List<ProcessInfo> processes = processService.getProcessesUsingHighCpu(5.0);
        displayProcesses(processes);
    }
    
    private void filterProcessesByHighMemory() {
        System.out.println("\n--- High Memory Usage Processes (> 100MB) ---");
        long threshold = 100 * 1024 * 1024; // 100MB in bytes
        List<ProcessInfo> processes = processService.getProcessesUsingHighMemory(threshold);
        displayProcesses(processes);
    }
    
    private void searchProcesses() {
        System.out.print("\nEnter search keyword: ");
        String keyword = scanner.nextLine();
        
        List<ProcessInfo> processes = processService.searchProcesses(keyword);
        System.out.println("--- Search results for: '" + keyword + "' ---");
        displayProcesses(processes);
    }
    
    private void killSingleProcess() {
        System.out.print("\nEnter PID to kill: ");
        try {
            long pid = Long.parseLong(scanner.nextLine());
            
            // Verify process exists
            Optional<ProcessInfo> process = processService.getProcessById(pid);
            if (process.isEmpty()) {
                System.out.println("Process with PID " + pid + " not found.");
                return;
            }
            
            System.out.println("Found process: " + process.get().name());
            System.out.print("Are you sure you want to kill this process? (y/N): ");
            String confirmation = scanner.nextLine();
            
            if ("y".equalsIgnoreCase(confirmation)) {
                if (processService.killProcess(pid)) {
                    System.out.println("Process " + pid + " killed successfully.");
                } else {
                    System.out.println("Failed to kill process " + pid);
                }
            } else {
                System.out.println("Kill cancelled.");
            }
            
        } catch (NumberFormatException e) {
            System.out.println("Invalid PID format. Please enter a number.");
        }
    }
    
    private void killMultipleProcesses() {
        System.out.print("\nEnter PIDs to kill (comma-separated): ");
        String input = scanner.nextLine();
        
        Set<Long> pids = parsePids(input);
        if (pids.isEmpty()) {
            System.out.println("No valid PIDs provided.");
            return;
        }
        
        // Show which processes will be killed
        System.out.println("Processes to kill:");
        pids.forEach(pid -> {
            processService.getProcessById(pid)
                .ifPresentOrElse(
                    p -> System.out.println("  " + pid + ": " + p.name()),
                    () -> System.out.println("  " + pid + ": [Not found]")
                );
        });
        
        System.out.print("Are you sure you want to kill these processes? (y/N): ");
        String confirmation = scanner.nextLine();
        
        if ("y".equalsIgnoreCase(confirmation)) {
            if (processService.killProcesses(pids)) {
                System.out.println("All processes killed successfully.");
            } else {
                System.out.println("Some processes may not have been killed successfully.");
            }
        } else {
            System.out.println("Kill cancelled.");
        }
    }
    
    private Set<Long> parsePids(String input) {
        return Arrays.stream(input.split(","))
            .map(String::trim)
            .filter(s -> !s.isEmpty())
            .map(this::parseLongSafe)
            .filter(Optional::isPresent)
            .map(Optional::get)
            .collect(Collectors.toSet());
    }
    
    private Optional<Long> parseLongSafe(String s) {
        try {
            return Optional.of(Long.parseLong(s));
        } catch (NumberFormatException e) {
            System.out.println("Invalid PID: " + s);
            return Optional.empty();
        }
    }
    
    private void displayProcesses(List<ProcessInfo> processes) {
        if (processes.isEmpty()) {
            System.out.println("No processes found.");
            return;
        }
        
        // Show process count and total memory
        long totalMemory = processes.stream()
            .mapToLong(ProcessInfo::memoryBytes)
            .sum();
        double avgCpu = processes.stream()
            .mapToDouble(ProcessInfo::cpuUsage)
            .average()
            .orElse(0.0);
        
        System.out.printf("Found %d processes | Total Memory: %s | Avg CPU: %.1f%%%n",
            processes.size(), formatMemory(totalMemory), avgCpu);
        
        // Display table header
        System.out.printf("%-8s %-25s %-12s %-10s %-12s %-8s%n", 
            "PID", "NAME", "USER", "CPU", "MEMORY", "STATE");
        System.out.println("-".repeat(85));
        
        // Display processes
        processes.forEach(this::displayProcess);
    }
    
    private void displayProcess(ProcessInfo process) {
        System.out.printf("%-8d %-25s %-12s %-10s %-12s %-8s%n",
            process.pid(),
            truncate(process.name(), 23),
            truncate(process.user(), 10),
            process.getFormattedCpu(),
            process.getFormattedMemory(),
            truncate(process.state(), 6)
        );
    }
    
    private String truncate(String text, int maxLength) {
        if (text.length() <= maxLength) return text;
        return text.substring(0, maxLength - 3) + "...";
    }
    
    private String formatMemory(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.1f KB", bytes / 1024.0);
        if (bytes < 1024 * 1024 * 1024) return String.format("%.1f MB", bytes / (1024.0 * 1024.0));
        return String.format("%.1f GB", bytes / (1024.0 * 1024.0 * 1024.0));
    }
}