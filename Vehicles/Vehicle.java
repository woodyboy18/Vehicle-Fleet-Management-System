package Vehicles;

import Exceptions.InvalidOperationException;
import Exceptions.InsufficientFuelException;
import Exceptions.OverloadException;

public abstract class Vehicle implements Comparable<Vehicle> {

    private String id;

    private String model;

    private double maxSpeed;

    protected double currentMileage; 

    
    public Vehicle(String id, String model, double maxSpeed, double currentMileage) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Vehicle ID cannot be empty.");
        }

        this.id = id;

        this.model = model;

        this.maxSpeed = maxSpeed;

        this.currentMileage = currentMileage;
    }

   
    public abstract void move(double distance)
            throws InvalidOperationException, InsufficientFuelException;

    public abstract double calculateFuelEfficiency();

    public abstract double estimateJourneyTime(double distance);

    
    public void refuel(double amount) throws InvalidOperationException {

        throw new InvalidOperationException("This vehicle cannot be refueled.");
    }

    public double consumeFuel(double distance) throws InsufficientFuelException, InvalidOperationException {

        throw new InvalidOperationException("This vehicle cannot consume fuel.");
    }


    public void boardPassengers(int count) throws OverloadException, InvalidOperationException {

        throw new InvalidOperationException("This vehicle cannot board passengers.");
    }

    
    public void displayInfo() {

        System.out.println("ID: " + id + ", Model: " + model 
            + ", Max Speed: " + maxSpeed + " km/h, Mileage: " + currentMileage + " km");
    }

    public double getCurrentMileage() {

        return currentMileage;

    }

    public String getId() {

        return id;

    }

    public String getModel() { return model; }

    public double getMaxSpeed() {

        return maxSpeed;

    }

    protected void addMileage(double distance) {

        this.currentMileage += distance;

    }

    
    @Override
    public int compareTo(Vehicle other) {

        return Double.compare(other.calculateFuelEfficiency(), this.calculateFuelEfficiency());
        
    }
}
