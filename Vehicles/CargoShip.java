package Vehicles;

import Interfaces.CargoCarrier;
import Interfaces.FuelConsumable;
import Interfaces.Maintainable;
import Exceptions.InvalidOperationException;
import Exceptions.InsufficientFuelException;
import Exceptions.OverloadException;

public class CargoShip extends WaterVehicle implements CargoCarrier, Maintainable, FuelConsumable {

    private final double cargoCapacity = 50000.0;

    private double currentCargo;

    private boolean maintenanceNeeded;

    private double fuelLevel;


    // Constructor
    public CargoShip(String id, String model, double maxSpeed, boolean hasSail) {

        super(id, model, maxSpeed, 0.0, hasSail); 

        this.currentCargo = 0;

        this.maintenanceNeeded = false;

        this.fuelLevel = 0; 
    }


    @Override
    public void move(double distance) throws InvalidOperationException, InsufficientFuelException {

        if (distance <= 0) {
            throw new InvalidOperationException("Distance must be positive.");
        }

        if (!getHasSail()) {

            double requiredFuel = distance / calculateFuelEfficiency();

            if (fuelLevel < requiredFuel) {
                throw new InsufficientFuelException("Not enough fuel to sail.");
            }

            fuelLevel -= requiredFuel;
        }

        addMileage(distance);

        System.out.println("Sailing with cargo for " + distance + " km... ");

        if (getCurrentMileage() > 10000) {
            maintenanceNeeded = true;
        }

        System.out.println(getId() + " moved " + distance + " km successfully. ");

        
    }


    @Override
    public double calculateFuelEfficiency() {

        if (getHasSail()) {
            return 0.0;
        }

        return 4.0; 
    }


    @Override
    public void refuel(double amount) throws InvalidOperationException {

        if (getHasSail()) {
            throw new InvalidOperationException("Sail-powered ships do not use fuel.");
        }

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
    public double consumeFuel(double distance) throws InsufficientFuelException, InvalidOperationException {

        if (getHasSail()) {
            throw new InvalidOperationException("Sail-powered ships do not consume fuel.");
        }

        double requiredFuel = distance / calculateFuelEfficiency();

        if (fuelLevel < requiredFuel) {
            throw new InsufficientFuelException("Not enough fuel.");
        }

        fuelLevel -= requiredFuel;

        return requiredFuel;
    }


    @Override
    public void loadCargo(double weight) throws OverloadException {

        if (currentCargo + weight > cargoCapacity) {
            throw new OverloadException("Cargo overload! Max capacity: " + cargoCapacity + " kg");
        }

        currentCargo += weight;
    }

    @Override
    public void unloadCargo(double weight) throws InvalidOperationException {

        if (weight > currentCargo) {
            throw new InvalidOperationException("Not enough cargo to unload.");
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

        System.out.println("CargoShip " + getId() + " maintenance performed. ");
    }
}
