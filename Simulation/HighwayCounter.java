package Simulation;

public class HighwayCounter {

    // Shared highway distance in kilometers (sum across all vehicles)
    public static int highwayDistance = 0;

    // Reset counter before starting a new simulation run
    public static void reset() {
        highwayDistance = 0;
    }

    // UNSYNCHRONISED increment
    public static void incrementUnsync() {
        highwayDistance++;
    }

    // SYNCHRONISED increment
    public synchronized static void incrementSync() {
        highwayDistance++;
    }

    // Default behaviour: use unsynchronised version (backwards compatibility)
    public static void increment() {
        incrementUnsync();
    }
}
