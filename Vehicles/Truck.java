package Vehicles;

import Interfaces.CargoCarrier;
import Interfaces.FuelConsumable;
import Interfaces.Maintainable;
import Exceptions.InvalidOperationException;
import Exceptions.InsufficientFuelException;
import Exceptions.OverloadException;

public class Truck extends LandVehicle implements FuelConsumable, CargoCarrier, Maintainable {

    private double fuelLevel;
    private final double cargoCapacity = 5000.0;
    private double currentCargo = 0;
    private boolean maintenanceNeeded = false;

    public Truck(String id, String model, double maxSpeed, double currentMileage, int numWheels) {
        super(id, model, maxSpeed, currentMileage, numWheels);
        this.fuelLevel = 0;
    }

    @Override
    public void move(double distance) throws InvalidOperationException, InsufficientFuelException {

        if (distance < 0) {
            throw new InvalidOperationException("Distance cannot be negative.");
        }

        double efficiency = calculateFuelEfficiency();
        double fuelRequired = distance / efficiency;

        if (fuelLevel < fuelRequired) {
            throw new InsufficientFuelException("Not enough fuel to move " + distance + " km.");
        }

        System.out.println("Hauling cargo ");
        fuelLevel -= fuelRequired;

        // FIX: clamp near-zero floating values to 0
        if (fuelLevel < 0.001) fuelLevel = 0;

        currentMileage += distance;

        if (currentMileage > 10000) {
            maintenanceNeeded = true;
        }

        // Show odometer and remaining fuel like Car/Bus do
        System.out.printf("%s moved %.2f km. (Fuel left: %.2f L, Odometer: %.2f km)%n",
                getId(), distance, fuelLevel, currentMileage);
    }

    @Override
    public double calculateFuelEfficiency() {

        double efficiency = 8.0;

        // Extra load reduces efficiency
        if (currentCargo > (cargoCapacity / 2)) {
            efficiency *= 0.9;
        }

        return efficiency;
    }

    @Override
    public void refuel(double amount) throws InvalidOperationException {
        if (amount <= 0) {
            throw new InvalidOperationException("Refuel amount must be positive.");
        }
        fuelLevel += amount;
    }

    @Override
    public double getFuelLevel() {
        return fuelLevel;
    }

    @Override
    public double consumeFuel(double distance) throws InsufficientFuelException {

        double fuelRequired = distance / calculateFuelEfficiency();

        if (fuelLevel < fuelRequired) {
            throw new InsufficientFuelException("Not enough fuel for distance " + distance);
        }

        fuelLevel -= fuelRequired;

        // FIX: clamp near-zero floating values
        if (fuelLevel < 0.001) fuelLevel = 0;

        return fuelRequired;
    }

    @Override
    public void loadCargo(double weight) throws OverloadException {
        if (currentCargo + weight > cargoCapacity) {
            throw new OverloadException("Cargo capacity exceeded.");
        }
        currentCargo += weight;
    }

    @Override
    public void unloadCargo(double weight) throws InvalidOperationException {
        if (weight > currentCargo) {
            throw new InvalidOperationException("Cannot unload more cargo than currently loaded.");
        }
        currentCargo -= weight;
    }

    @Override
    public double getCargoCapacity() {
        return cargoCapacity;
    }

    @Override
    public double getCurrentCargo() {
        return currentCargo;
    }

    @Override
    public void scheduleMaintenance() {
        maintenanceNeeded = true;
    }

    @Override
    public boolean needsMaintenance() {
        return maintenanceNeeded;
    }

    @Override
    public void performMaintenance() {
        maintenanceNeeded = false;
        System.out.println("Truck " + getId() + " maintenance performed.");
    }
}
