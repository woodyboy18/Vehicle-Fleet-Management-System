package Simulation;

import java.util.ArrayList;
import java.util.List;
import Vehicles.Vehicle;
import Fleet.FleetManager;
import Interfaces.FuelConsumable;

public class SimulationController {

    private FleetManager fleetManager;
    private List<VehicleThread> threads = new ArrayList<>();
    private boolean synchronizedMode = false;   // true → use synchronised counter

    public SimulationController(FleetManager fleetManager) {
        this.fleetManager = fleetManager;
    }

    public void startSimulation(boolean useSynchronizedCounter) {
        stopSimulation(); // reset if already running
        HighwayCounter.reset();
        this.synchronizedMode = useSynchronizedCounter;

        threads.clear();

        for (Vehicle v : fleetManager.getFleet()) {
            // Only start simulation threads for vehicles that actually have fuel
            if (v instanceof FuelConsumable f && f.getFuelLevel() <= 0) {
                System.out.println(v.getId() + " has 0 fuel. Thread not started.");
                continue;
            }

            VehicleThread vt = new VehicleThread(v, useSynchronizedCounter);
            threads.add(vt);
            vt.start();
        }
    }

    // Default: start in UNSYNCHRONISED mode (for backwards compatibility)
    public void startSimulation() {
        startSimulation(false);
    }

    public void pauseSimulation() {
        for (VehicleThread vt : threads) {
            vt.pauseThread();
        }
    }

    public void resumeSimulation() {
        for (VehicleThread vt : threads) {
            vt.resumeThread();
        }
    }

    public void stopSimulation() {
        for (VehicleThread vt : threads) {
            vt.stopThread();
        }
        // Clear the list so GUI knows there are no active simulation threads
        threads.clear();
    }

    public int getHighwayDistance() {
        return HighwayCounter.highwayDistance;
    }

    // Sum of all individual vehicle odometers ("true" total distance)
    public double getTotalVehicleDistance() {
        double total = 0.0;
        for (Vehicle v : fleetManager.getFleet()) {
            total += v.getCurrentMileage();
        }
        return total;
    }

    // Difference between true distance and shared counter
    public double getDistanceDifference() {
        return getTotalVehicleDistance() - getHighwayDistance();
    }

    public boolean isSynchronizedMode() {
        return synchronizedMode;
    }

    public List<VehicleThread> getThreads() {
        return threads;
    }

    // Returns true if at least one vehicle thread is still alive (simulation running)
    public boolean hasActiveSimulation() {
        for (VehicleThread vt : threads) {
            if (vt.isAlive()) {
                return true;
            }
        }
        return false;
    }
}
