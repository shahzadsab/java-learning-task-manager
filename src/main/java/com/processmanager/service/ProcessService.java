package main.java.com.processmanager.service;

import main.java.com.processmanager.model.ProcessInfo;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface ProcessService {
    
    // Basic operations
    List<ProcessInfo> getAllProcesses();
    Optional<ProcessInfo> getProcessById(long pid);
    
    // Process management
    boolean killProcess(long pid);
    boolean killProcesses(Set<Long> pids);
    
    // Filtering using Streams
    List<ProcessInfo> getProcessesByName(String name);
    List<ProcessInfo> getProcessesUsingHighCpu(double threshold);
    List<ProcessInfo> getProcessesUsingHighMemory(long thresholdBytes);
    
    // Sorting using Streams
    List<ProcessInfo> getProcessesSortedByPid();
    List<ProcessInfo> getProcessesSortedByCpuUsage();
    List<ProcessInfo> getProcessesSortedByMemoryUsage();
    
    // Search
    List<ProcessInfo> searchProcesses(String keyword);
}