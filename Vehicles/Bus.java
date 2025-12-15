package Vehicles;

import Interfaces.CargoCarrier;
import Interfaces.FuelConsumable;
import Interfaces.Maintainable;
import Interfaces.PassengerCarrier;
import Exceptions.InvalidOperationException;
import Exceptions.InsufficientFuelException;
import Exceptions.OverloadException;

public class Bus extends LandVehicle implements FuelConsumable, PassengerCarrier, CargoCarrier, Maintainable {

    private double fuelLevel = 0;

    private final int passengerCapacity = 50;
    private int currentPassengers = 0;

    private final double cargoCapacity = 500.0;
    private double currentCargo = 0;

    private boolean maintenanceNeeded = false;

    // Constructor
    public Bus(String id, String model, double maxSpeed, double currentMileage, int numWheels) {
        super(id, model, maxSpeed, currentMileage, numWheels);
    }

    @Override
    public void move(double distance) throws InvalidOperationException, InsufficientFuelException {

        if (distance <= 0) {
            throw new InvalidOperationException("Distance must be positive.");
        }

        double fuelRequired = distance / calculateFuelEfficiency();

        if (fuelLevel < fuelRequired) {
            throw new InsufficientFuelException("Not enough fuel to move " + distance + " km.");
        }

        System.out.println("Transporting passengers and cargo...");
        fuelLevel -= fuelRequired;

        // FIX: Clamp extremely small fuel values to zero
        if (fuelLevel < 0.001) fuelLevel = 0;

        currentMileage += distance;

        if (currentMileage > 10000) {
            maintenanceNeeded = true;
        }

        System.out.printf("%s moved %.2f km. (Fuel left: %.2f L, Odometer: %.2f km)%n",
                getId(), distance, fuelLevel, currentMileage);

        currentPassengers = 0;
    }

    @Override
    public double calculateFuelEfficiency() {
        return 10.0;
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

        // FIX: Clamp tiny floating point values
        if (fuelLevel < 0.001) fuelLevel = 0;

        return fuelRequired;
    }

    @Override
    public void boardPassengers(int count) throws OverloadException {
        if (currentPassengers + count > passengerCapacity) {
            throw new OverloadException("Passenger capacity exceeded.");
        }
        currentPassengers += count;
    }

    @Override
    public void disembarkPassengers(int count) throws InvalidOperationException {
        if (count > currentPassengers) {
            throw new InvalidOperationException("Cannot disembark more passengers than onboard.");
        }
        currentPassengers -= count;
    }

    @Override
    public int getPassengerCapacity() {
        return passengerCapacity;
    }

    @Override
    public int getCurrentPassengers() {
        return currentPassengers;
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
        System.out.println("Bus " + getId() + " maintenance performed. ");
    }
}
