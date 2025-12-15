package Vehicles;

import Interfaces.FuelConsumable;
import Interfaces.Maintainable;
import Interfaces.PassengerCarrier;
import Exceptions.InvalidOperationException;
import Exceptions.InsufficientFuelException;
import Exceptions.OverloadException;

public class Car extends LandVehicle implements FuelConsumable, PassengerCarrier, Maintainable {

    private double fuelLevel;
    private final int passengerCapacity = 5;
    private int currentPassengers = 0;
    private boolean maintenanceNeeded = false;

    public Car(String id, String model, double maxSpeed, double currentMileage, int numWheels) {
        super(id, model, maxSpeed, currentMileage, numWheels);

        if (numWheels != 4) {
            throw new IllegalArgumentException("A car must have exactly 4 wheels.");
        }
        this.fuelLevel = 0;
    }

    @Override
    public void move(double distance) throws InvalidOperationException, InsufficientFuelException {
        if (distance <= 0) throw new InvalidOperationException("Distance must be positive.");

        double fuelRequired = distance / calculateFuelEfficiency();
        if (fuelLevel < fuelRequired)
            throw new InsufficientFuelException("Not enough fuel to move " + distance + " km.");

        System.out.println("Driving on the road...");
        fuelLevel -= fuelRequired;

        // FIX: clamp fuel to 0 if extremely small
        if (fuelLevel < 0.001) fuelLevel = 0;

        currentMileage += distance;

        if (currentMileage > 10000) maintenanceNeeded = true;

        System.out.printf("%s moved %.2f km. (Fuel left: %.2f L, Odometer: %.2f km)%n",
                getId(), distance, fuelLevel, currentMileage);
        
        currentPassengers = 0;
    }

    @Override
    public double calculateFuelEfficiency() {
        return 15.0; // 15 km per liter
    }

    @Override
    public void refuel(double amount) throws InvalidOperationException {
        if (amount <= 0)
            throw new InvalidOperationException("Refuel amount must be positive.");
        fuelLevel += amount;
    }

    @Override
    public double getFuelLevel() { return fuelLevel; }

    @Override
    public double consumeFuel(double distance) throws InsufficientFuelException {
        double req = distance / calculateFuelEfficiency();
        if (fuelLevel < req)
            throw new InsufficientFuelException("Not enough fuel for " + distance + " km.");

        fuelLevel -= req;

        // FIX: clamp fuel to 0 if extremely small
        if (fuelLevel < 0.001) fuelLevel = 0;

        return req;
    }

    @Override
    public void boardPassengers(int count) throws OverloadException {
        if (currentPassengers + count > passengerCapacity)
            throw new OverloadException("Passenger capacity exceeded.");
        currentPassengers += count;
    }

    @Override
    public void disembarkPassengers(int count) throws InvalidOperationException {
        if (count > currentPassengers)
            throw new InvalidOperationException("Cannot disembark more passengers than onboard.");
        currentPassengers -= count;
    }

    @Override
    public int getPassengerCapacity() { return passengerCapacity; }

    @Override
    public int getCurrentPassengers() { return currentPassengers; }

    @Override
    public void scheduleMaintenance() { maintenanceNeeded = true; }

    @Override
    public boolean needsMaintenance() { return maintenanceNeeded; }

    @Override
    public void performMaintenance() {
        maintenanceNeeded = false;
        System.out.println("Car " + getId() + " maintenance performed.");
    }
}
