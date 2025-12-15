package Vehicles;

import Interfaces.CargoCarrier;
import Interfaces.FuelConsumable;
import Interfaces.Maintainable;
import Interfaces.PassengerCarrier;
import Exceptions.InvalidOperationException;
import Exceptions.InsufficientFuelException;
import Exceptions.OverloadException;

public class Airplane extends AirVehicle implements FuelConsumable, PassengerCarrier, CargoCarrier, Maintainable {

    private double fuelLevel;

    private final int passengerCapacity = 200;

    private int currentPassengers;

    private final double cargoCapacity = 10000.0; 

    private double currentCargo;

    private boolean maintenanceNeeded;


    // Constructor
    public Airplane(String id, String model, double maxSpeed, double maxAltitude) throws InvalidOperationException {

        super(id, model, maxSpeed, maxAltitude);

        this.fuelLevel = 0;

        this.currentPassengers = 0;

        this.currentCargo = 0;

        this.maintenanceNeeded = false;
    }


   @Override
    public void move(double distance) throws InvalidOperationException, InsufficientFuelException {

        if (distance <= 0) {
            throw new InvalidOperationException("Distance must be positive.");
        }

        double requiredFuel = distance / calculateFuelEfficiency();

        if (fuelLevel < requiredFuel) {
            throw new InsufficientFuelException("Not enough fuel to fly.");
        }

        fuelLevel -= requiredFuel;
        addMileage(distance);

        System.out.println("Flying at " + getMaxAltitude() + " meters for " + distance + " km...");

        if (getCurrentMileage() > 10000) {
            maintenanceNeeded = true;
        }

        //  Clean, readable output
        System.out.printf("%s moved %.2f km. (Fuel left: %.2f L, Odometer: %.2f km)%n",
            getId(), distance, fuelLevel, getCurrentMileage());

    // Reset passengers to zero after flight
        currentPassengers = 0;
    }


    @Override
    public double calculateFuelEfficiency() {

        return 5.0; 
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

        double requiredFuel = distance / calculateFuelEfficiency();

        if (fuelLevel < requiredFuel) {
            throw new InsufficientFuelException("Not enough fuel.");
        }

        fuelLevel -= requiredFuel;

        return requiredFuel;
    }


    @Override
    public void boardPassengers(int count) throws OverloadException {

        if (currentPassengers + count > passengerCapacity) {
            throw new OverloadException("Passenger overload! Max capacity: " + passengerCapacity);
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

        return maintenanceNeeded || getCurrentMileage() > 10000;
    }

    @Override
    public void performMaintenance() {

        maintenanceNeeded = false;

        System.out.println("Airplane " + getId() + " maintenance performed. ");
    }
}
