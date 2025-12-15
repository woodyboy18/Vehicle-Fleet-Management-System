import Fleet.FleetManager;
import Vehicles.*;
import GUI.SimulatorGUI;
import Interfaces.FuelConsumable;

public class MainGUI {

    public static void main(String[] args) {
        FleetManager fm = new FleetManager();

        try {
            // Using your exact constructors
            fm.addVehicle(new Car("C001", "HondaCity", 180.0, 0, 4));
            fm.addVehicle(new Truck("T001", "TataHeavy", 120.0, 0, 6));
            fm.addVehicle(new Bus("B001", "Volvo", 100.0, 0, 6));
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }

        // Give initial fuel so simulation can start
        for (Vehicles.Vehicle v : fm.getFleet()) {
            if (v instanceof FuelConsumable f) {
                try { f.refuel(0); } catch (Exception ex) {}
            }
        }

        // Launch GUI
        new SimulatorGUI(fm);
    }
}
