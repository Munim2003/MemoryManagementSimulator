import java.util.ArrayList;
import java.util.List;
import java.util.Random;


public class MemoryManagementSimulator {


    private static final int TOTAL_MEMORY_GB = 16;
    private static final int TOTAL_PAGES = 100;
    private static final int PAGE_SIZE_MB = 160;
    private static final int STARTING_ADDRESS = 2000;
    private static final int MB_PER_RANDOM_UNIT = 80;

    private int[] memoryPages;

    private List<ProcessInfo> processes;

    private Random random;

    private static class ProcessInfo {
        int processId;
        int startingAddress;
        int processSizeMB;
        int unusedSpaceMB;
        int pagesAllocated;

        public ProcessInfo(int processId, int startingAddress, int processSizeMB,
                           int unusedSpaceMB, int pagesAllocated) {
            this.processId = processId;
            this.startingAddress = startingAddress;
            this.processSizeMB = processSizeMB;
            this.unusedSpaceMB = unusedSpaceMB;
            this.pagesAllocated = pagesAllocated;
        }
    }

    public MemoryManagementSimulator() {
        memoryPages = new int[TOTAL_PAGES];
        processes = new ArrayList<>();
        random = new Random();

        for (int i = 0; i < TOTAL_PAGES; i++) {
            memoryPages[i] = 0;
        }
    }

    public void userMemoryAllocation() {
        int processId = 1;
        int currentAddress = STARTING_ADDRESS;
        int currentPageIndex = 0;

        System.out.println("Starting Memory Allocation Process...\n");
        System.out.println("Total Memory: " + TOTAL_MEMORY_GB + " GB");
        System.out.println("Total Pages: " + TOTAL_PAGES);
        System.out.println("Page Size: " + PAGE_SIZE_MB + " MB\n");
        System.out.println("=".repeat(80));

        while (currentPageIndex < TOTAL_PAGES) {
            int randomUnits = random.nextInt(30) + 1;
            int processSizeMB = randomUnits * MB_PER_RANDOM_UNIT;

            int pagesNeeded = (int) Math.ceil((double) processSizeMB / PAGE_SIZE_MB);

            if (currentPageIndex + pagesNeeded > TOTAL_PAGES) {
                System.out.println("\nNot enough memory pages for Process " + processId);
                System.out.println("Required pages: " + pagesNeeded + ", Available pages: "
                        + (TOTAL_PAGES - currentPageIndex));
                break;
            }

            int totalAllocatedMB = pagesNeeded * PAGE_SIZE_MB;
            int unusedSpaceMB = totalAllocatedMB - processSizeMB;

            for (int i = 0; i < pagesNeeded; i++) {
                memoryPages[currentPageIndex + i] = processId;
            }

            ProcessInfo process = new ProcessInfo(processId, currentAddress,
                    processSizeMB, unusedSpaceMB, pagesNeeded);
            processes.add(process);

            System.out.println("Process " + processId + " allocated:");
            System.out.println("  Random Units: " + randomUnits);
            System.out.println("  Process Size: " + processSizeMB + " MB");
            System.out.println("  Pages Needed: " + pagesNeeded);
            System.out.println("  Starting Address: " + currentAddress);
            System.out.println("  Unused Space: " + unusedSpaceMB + " MB");
            System.out.println("-".repeat(80));

            currentPageIndex += pagesNeeded;
            currentAddress += totalAllocatedMB;
            processId++;
        }

        System.out.println("\nMemory Allocation Complete!");
        System.out.println("Total Processes Allocated: " + processes.size());
        System.out.println("Total Pages Used: " + currentPageIndex + " / " + TOTAL_PAGES);
        System.out.println("=".repeat(80) + "\n");
    }

    public void generateSummaryReport() {
        System.out.println("\n" + "=".repeat(100));
        System.out.println("MEMORY ALLOCATION SUMMARY REPORT");
        System.out.println("=".repeat(100));

        // Print table header
        System.out.printf("%-15s %-30s %-30s %-20s%n",
                "Process ID", "Starting Memory Address",
                "Size of Process (MB)", "Unused Space (MB)");
        System.out.println("-".repeat(100));

        for (ProcessInfo process : processes) {
            System.out.printf("%-15d %-30d %-30d %-20d%n",
                    process.processId,
                    process.startingAddress,
                    process.processSizeMB,
                    process.unusedSpaceMB);
        }

        System.out.println("=".repeat(100));

        printStatistics();
    }

    private void printStatistics() {
        int totalProcessSizeMB = 0;
        int totalUnusedSpaceMB = 0;
        int totalPagesUsed = 0;

        for (ProcessInfo process : processes) {
            totalProcessSizeMB += process.processSizeMB;
            totalUnusedSpaceMB += process.unusedSpaceMB;
            totalPagesUsed += process.pagesAllocated;
        }

        int totalAllocatedMB = totalPagesUsed * PAGE_SIZE_MB;
        double memoryUtilization = (double) totalProcessSizeMB / totalAllocatedMB * 100;
        double internalFragmentation = (double) totalUnusedSpaceMB / totalAllocatedMB * 100;

        System.out.println("\nSTATISTICS:");
        System.out.println("-".repeat(100));
        System.out.println("Total Processes: " + processes.size());
        System.out.println("Total Pages Used: " + totalPagesUsed + " / " + TOTAL_PAGES);
        System.out.println("Total Memory Allocated: " + totalAllocatedMB + " MB (" +
                (totalAllocatedMB / 1024.0) + " GB)");
        System.out.println("Total Process Size: " + totalProcessSizeMB + " MB (" +
                (totalProcessSizeMB / 1024.0) + " GB)");
        System.out.println("Total Unused Space (Internal Fragmentation): " + totalUnusedSpaceMB +
                " MB (" + (totalUnusedSpaceMB / 1024.0) + " GB)");
        System.out.printf("Memory Utilization: %.2f%%%n", memoryUtilization);
        System.out.printf("Internal Fragmentation: %.2f%%%n", internalFragmentation);
        System.out.println("=".repeat(100));
    }

    public void displayMemoryMap() {
        System.out.println("\nMEMORY PAGE ALLOCATION MAP:");
        System.out.println("=".repeat(100));
        System.out.println("(Page Index: Process ID)");
        System.out.println("-".repeat(100));

        for (int i = 0; i < TOTAL_PAGES; i++) {
            if (i % 10 == 0 && i != 0) {
                System.out.println();
            }
            System.out.printf("P%02d:%02d  ", i, memoryPages[i]);
        }
        System.out.println("\n" + "=".repeat(100));
    }

    public static void main(String[] args) {
        System.out.println("\n");
        System.out.println("*".repeat(100));
        System.out.println("*" + " ".repeat(98) + "*");
        System.out.println("*" + " ".repeat(30) + "MEMORY MANAGEMENT SIMULATOR" + " ".repeat(41) + "*");
        System.out.println("*" + " ".repeat(98) + "*");
        System.out.println("*".repeat(100));
        System.out.println("\n");

        MemoryManagementSimulator simulator = new MemoryManagementSimulator();

        simulator.userMemoryAllocation();

        simulator.generateSummaryReport();

        simulator.displayMemoryMap();

        System.out.println("\n\nProgram terminated successfully.");
    }
}
