# macOS Task Manager

A Java-based console application that acts like a simplified Activity Monitor for macOS. Built to demonstrate core Java concepts including **Collections**, **Records**, **Streams API**, and **Interfaces**.

##  Learning Objectives

This project showcases:
- **Java Records** for immutable data classes
- **Collections Framework** (List, Set) for data management  
- **Streams API** for functional-style data processing
- **Interfaces** for clean architecture
- **Exception handling** in real-world scenarios

### Prerequisites
- macOS
- Java 17 or higher
- Terminal access

## Features

- ✅ List all running processes
- ✅ Sort processes by CPU/Memory usage
- ✅ Filter processes by name
- ✅ Search across process attributes
- ✅ Kill single or multiple processes
- ✅ Real-time process statistics

## Architecture

```
 process-manager/
 |___ model/ ProcessInfo # Immutable process data container
 |___ service/
 |______ ProcessService (Interface) Contract for process operations
 |______ MacProcessService (Implimentation) mac-specific
 
 Main # Console UI Interface application flow

```