package Simulation;

import Vehicles.Vehicle;
import Exceptions.InsufficientFuelException;
import Exceptions.InvalidOperationException;

public class VehicleThread extends Thread {

    private Vehicle vehicle;
    private boolean paused = false;
    private boolean running = true;
    private final boolean useSynchronizedCounter;

    public VehicleThread(Vehicle vehicle, boolean useSynchronizedCounter) {
        this.vehicle = vehicle;
        this.useSynchronizedCounter = useSynchronizedCounter;
    }

    // Backwards-compatible constructor: default to UNSYNCHRONISED mode
    public VehicleThread(Vehicle vehicle) {
        this(vehicle, false);
    }

    public void pauseThread() {
        paused = true;
    }

    public void resumeThread() {
        paused = false;
    }

    public void stopThread() {
        running = false;
    }

    @Override
    public void run() {
        while (running) {

            if (!paused) {
                try {
                    // Each loop represents a 1 km move on the highway
                    vehicle.move(1.0);

                    try {
                        Thread.sleep(100);

                    } catch (InterruptedException ignored) {}

                    if (useSynchronizedCounter) {
                        HighwayCounter.incrementSync();
                    } else {
                        HighwayCounter.incrementUnsync();
                    }

                } catch (InsufficientFuelException e) {
                    // When fuel becomes zero / insufficient, stop this thread completely
                    System.out.println(vehicle.getId() + " is out of fuel. Stopping simulation for this vehicle.");
                    running = false;
                } catch (InvalidOperationException e) {
                    System.out.println("Invalid move for " + vehicle.getId() + ": " + e.getMessage());
                }
            }


        }
    }

    public Vehicle getVehicle() {
        return vehicle;
    }
}
