package Vehicles;

public abstract class LandVehicle extends Vehicle {
    
    private int numWheels;

    
    public LandVehicle(String id, String model, double maxSpeed, double currentMileage, int numWheels) {

        super(id, model, maxSpeed, currentMileage);

        this.numWheels = numWheels;
    }

    @Override
    public double estimateJourneyTime(double distance) {

        double baseTime = distance / getMaxSpeed(); 

        return baseTime * 1.1; 
    }

    
    public int getNumWheels() {

        return numWheels;
        
    }
}
