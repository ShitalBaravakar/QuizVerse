package com.myquiz.app;

import java.util.ArrayList;
import java.util.List;

public class OsyQuestions {
    private static Question n(String t, String c, String a, String b, String d, String e) {
        return Q.make("Operating System", t, c, a, b, d, e);
    }

    public static List<Question> all() {
        List<Question> l = new ArrayList<>();
        l.add(n("Which part of the OS always stays in main memory and manages resources?", "Kernel", "Shell", "Compiler", "Text editor", "The kernel is the core of the OS and runs at all times."));
        l.add(n("Which type of OS executes jobs in groups without user interaction?", "Batch operating system", "Time sharing system", "Real-time system", "Distributed system", "Batch systems collect similar jobs and run them together."));
        l.add(n("Which UNIX system call creates a new process?", "fork()", "exec()", "wait()", "exit()", "fork() creates a child process as a copy of the parent."));
        l.add(n("Which of these is NOT a process state?", "Compiling", "Ready", "Running", "Waiting", "Typical states are new, ready, running, waiting and terminated."));
        l.add(n("What does PCB stand for?", "Process Control Block", "Program Control Block", "Process Computing Bus", "Priority Control Buffer", "The PCB stores all information about a process."));
        l.add(n("Which scheduling algorithm can cause starvation of long jobs?", "Shortest Job First", "Round Robin", "FCFS", "Multilevel feedback with aging", "Short jobs keep arriving and long jobs wait indefinitely."));
        l.add(n("Which scheduling algorithm uses a time quantum?", "Round Robin", "FCFS", "SJF non-preemptive", "Priority non-preemptive", "Round Robin gives each process a fixed time slice."));
        l.add(n("Which scheduling algorithm is non-preemptive by nature?", "FCFS", "Round Robin", "SRTF", "Preemptive priority", "FCFS runs a process until it finishes or blocks."));
        l.add(n("Which is NOT a necessary condition for deadlock?", "Context switching", "Mutual exclusion", "Hold and wait", "Circular wait", "The four conditions are mutual exclusion, hold and wait, no preemption, circular wait."));
        l.add(n("Banker's algorithm is used for", "Deadlock avoidance", "Memory allocation", "Disk scheduling", "Process creation", "It checks whether granting a request keeps the system in a safe state."));
        l.add(n("Semaphore operations are called", "wait and signal", "push and pop", "read and write", "open and close", "wait (P) decrements and signal (V) increments the semaphore."));
        l.add(n("A binary semaphore can take the values", "0 and 1", "0 to 10", "-1 and 1", "Any integer", "Binary semaphores are also called mutex locks."));
        l.add(n("The code segment that accesses shared resources is called", "Critical section", "Remainder section", "Entry section", "Kernel section", "Only one process should execute its critical section at a time."));
        l.add(n("Paging eliminates which problem?", "External fragmentation", "Internal fragmentation", "Page faults", "Deadlock", "Fixed-size frames remove external fragmentation."));
        l.add(n("Segmentation divides memory into", "Variable-sized logical units", "Fixed-size blocks", "Equal pages", "Cache lines", "Segments match logical parts like code, data and stack."));
        l.add(n("A page fault occurs when", "The required page is not in main memory", "The CPU is idle", "The disk is full", "A process terminates", "The OS must load the page from secondary storage."));
        l.add(n("Which page replacement algorithm gives the fewest page faults?", "Optimal", "FIFO", "LRU", "Random", "Optimal replaces the page not needed for the longest time."));
        l.add(n("Belady's anomaly is seen in", "FIFO page replacement", "LRU page replacement", "Optimal page replacement", "Clock algorithm", "With FIFO, more frames can cause more page faults."));
        l.add(n("Thrashing means", "Excessive paging activity", "High CPU speed", "A disk crash", "A virus attack", "The system spends more time swapping than executing."));
        l.add(n("What is the TLB?", "A cache of page table entries", "A disk buffer", "A type of RAM chip", "A scheduling queue", "The Translation Lookaside Buffer speeds up address translation."));
        l.add(n("Internal fragmentation is", "Unused space inside an allocated block", "Free holes between blocks", "Unused disk sectors", "Cache misses", "It occurs when the allocated block is larger than requested."));
        l.add(n("First fit memory allocation chooses", "The first hole big enough", "The smallest hole", "The largest hole", "A random hole", "It stops searching at the first suitable hole."));
        l.add(n("Virtual memory allows", "Running processes not fully in memory", "Faster CPU clock", "Unlimited disk space", "More cache memory", "Parts of the process stay on disk until needed."));
        l.add(n("Demand paging loads pages", "Only when they are needed", "All at start", "Randomly", "Only at shutdown", "Pages are brought in on first reference."));
        l.add(n("Which file allocation method suffers from external fragmentation?", "Contiguous", "Linked", "Indexed", "Hashed", "Contiguous files need continuous free blocks."));
        l.add(n("In UNIX, an inode stores", "File metadata", "Only the file name", "Only file data", "User passwords", "Inode holds owner, permissions, size and block pointers."));
        l.add(n("Which Linux command lists files in a directory?", "ls", "cd", "pwd", "cat", "ls lists directory contents."));
        l.add(n("Which Linux command shows the current directory?", "pwd", "ls", "mkdir", "touch", "pwd means print working directory."));
        l.add(n("The chmod command is used to", "Change file permissions", "Change owner name", "Create a directory", "Delete a file", "chmod modifies read, write and execute permissions."));
        l.add(n("Which command displays running processes?", "ps", "pwd", "mv", "echo", "ps reports a snapshot of current processes."));
        l.add(n("The kill command is used to", "Terminate a process", "Delete a file", "Shut down the network", "Format a disk", "kill sends a signal to a process, by default to end it."));
        l.add(n("The shell is", "A command interpreter", "A hardware part", "A file system", "A compiler", "The shell reads commands and passes them to the kernel."));
        l.add(n("Which is an example of a real-time OS?", "VxWorks", "Windows 11", "Ubuntu Desktop", "macOS", "VxWorks is used in embedded systems with strict deadlines."));
        l.add(n("Multiprogramming mainly increases", "CPU utilization", "Disk size", "Screen resolution", "Network speed", "The CPU switches to another job when one waits for I/O."));
        l.add(n("Multiprocessing means using", "More than one CPU", "More than one monitor", "More than one user", "More than one disk", "Multiple processors execute tasks in parallel."));
        l.add(n("SPOOLING stands for", "Simultaneous Peripheral Operations On-Line", "Simple Processing Of Online Lists", "Serial Port Output On Line", "System Program Operation Of Logs", "Spooling buffers I/O data, for example for printers."));
        l.add(n("An interrupt is", "A signal that needs the CPU's attention", "A program error only", "A type of memory", "A file format", "The CPU pauses its work to run an interrupt handler."));
        l.add(n("A context switch involves", "Saving one process state and loading another", "Formatting memory", "Changing the user", "Rebooting the system", "The PCB stores and restores the process state."));
        l.add(n("A thread is often called a", "Lightweight process", "Heavyweight process", "Virtual disk", "Device driver", "Threads share the process resources and are cheap to create."));
        l.add(n("Which resource is private to each thread?", "Stack", "Code section", "Global data", "Open files", "Each thread has its own stack and registers."));
        l.add(n("A zombie process is one that", "Has finished but still has a process table entry", "Is running very slowly", "Has no parent", "Uses all the memory", "The parent has not yet read its exit status."));
        l.add(n("An orphan process is one whose", "Parent has terminated", "Child has terminated", "Memory is full", "Priority is zero", "Orphans are adopted by the init process."));
        l.add(n("Turnaround time is", "Completion time minus arrival time", "Burst time plus waiting time only", "Arrival time minus burst time", "Response time minus waiting time", "It is the total time from submission to completion."));
        l.add(n("Waiting time equals", "Turnaround time minus burst time", "Completion time plus burst time", "Arrival time minus burst time", "Burst time minus turnaround time", "Waiting time is the time spent in the ready queue."));
        l.add(n("The SSTF disk scheduling algorithm selects", "The request closest to the current head position", "The oldest request", "The farthest request", "A random request", "SSTF means Shortest Seek Time First."));
        l.add(n("SCAN disk scheduling is also called", "Elevator algorithm", "Circular algorithm", "Banker's algorithm", "Clock algorithm", "The head moves like an elevator in one direction, then reverses."));
        l.add(n("RAID level 1 uses", "Mirroring", "Striping without parity", "Double parity", "No redundancy", "Data is duplicated on two disks."));
        l.add(n("The bootstrap program is usually stored in", "ROM or firmware", "Cache", "Hard disk partition table", "RAM", "It runs at power on and loads the OS kernel."));
        l.add(n("A microkernel", "Keeps only minimal services in the kernel", "Contains all services in the kernel", "Has no kernel", "Runs only on servers", "Other services run in user space."));
        l.add(n("Which Linux directory usually contains user home folders?", "/home", "/bin", "/etc", "/dev", "Each user has a folder under /home."));
        return l;
    }
}
