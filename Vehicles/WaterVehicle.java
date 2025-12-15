package Vehicles;

public abstract class WaterVehicle extends Vehicle {

    private boolean hasSail;

    public WaterVehicle(String id, String model, double maxSpeed, double currentMileage, boolean hasSail) {
        super(id, model, maxSpeed, currentMileage);
        this.hasSail = hasSail;
    }


    public boolean getHasSail() {

        return hasSail;

    }

    @Override
    public double estimateJourneyTime(double distance) {

        if (distance < 0) {

            System.out.println("Warning: Distance cannot be negative. Returning 0.");

            return 0;

        }

        double base = distance / getMaxSpeed();

        return base * 1.15; 
        
    }
}