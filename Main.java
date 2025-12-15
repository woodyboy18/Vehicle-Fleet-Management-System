import Fleet.FleetManager;
import Vehicles.*;
import Interfaces.*;
import Exceptions.*;

import java.util.*;

/**
 * Main CLI entry point.
 * Behaviour:
 *   • Default sample fleet is loaded at startup.
 *   • No console spam from auto-added vehicles.
 *   • When a user adds a vehicle, prints: "<Type> <ID> is added."
 */
public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final FleetManager manager = new FleetManager();
    private static String activeSaveFile = null;   // file selected after first Save Fleet

    public static void main(String[] args) {
        seedInitialFleet();    // initial fleet creation (silent additions)
        cliLoop();
        scanner.close();
    }

    
       //Load default fleet quietly (no per‑vehicle messages)
       
    private static void seedInitialFleet() {
        try {
            manager.addVehicle(new Car("C001", "HondaCity", 180.0, 0, 4));
            manager.addVehicle(new Truck("T001", "TataHeavy", 120.0, 0, 6));
            manager.addVehicle(new Bus("B001", "Volvo", 100.0, 0, 6));
            manager.addVehicle(new Airplane("A001", "Boeing737", 850.0, 12000));
            manager.addVehicle(new CargoShip("S001", "Maersk", 45.0, true));
            
        } catch (Exception e) {
            System.out.println("Fleet seed error: " + e.getMessage());
        }
    }

    
       //CLI Loop
       
    private static void cliLoop() {
        while (true) {
            printMenu();
            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> addVehicle();
                    case "2" -> removeVehicle();
                    case "3" -> startJourney();
                    case "4" -> refuelAll();
                    case "5" -> {
                        manager.maintainAll();
                        autoSaveIfActive();
                        System.out.println("Maintenance performed.");
                    }
                    case "6" -> System.out.println(manager.generateReport());
                    case "7" -> saveFleet();
                    case "8" -> loadFleet();
                    case "9" -> searchByType();
                    case "10" -> listMaintenanceNeeds();
                    case "11" -> displaySortedByModel();
                    case "12" -> showFastestAndSlowest();
                    case "13" -> showDistinctModels();
                    case "14" -> {
                        System.out.println("System exited!");
                        return;
                    }
                    default -> System.out.println("Invalid menu number! Please enter 1–14.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void printMenu() {
        System.out.println("""
=== Fleet Management CLI ===
1. Add Vehicle
2. Remove Vehicle
3. Start Journey
4. Refuel All
5. Perform Maintenance
6. Generate Report
7. Save Fleet
8. Load Fleet
9. Search by Type
10.List Vehicles Needing Maintenance
11.Display Fleet Sorted by Model Name
12.Show Fastest / Slowest Vehicles
13.Display Distinct Model Names
14.EXIT
Select an option:
""");
    }

    
       //Core Operations
      
    private static void startJourney() {
        System.out.print("Enter vehicle ID to move: ");
        String id = scanner.nextLine().trim();

        try {
            System.out.print("Enter distance (km): ");
            double distance = Double.parseDouble(scanner.nextLine().trim());

            Vehicle v = manager.getFleet().stream()
                    .filter(x -> x.getId().equalsIgnoreCase(id))
                    .findFirst()
                    .orElse(null);

            if (v == null) {
                System.out.println("Vehicle not found!");
                return;
            }

            if (v instanceof FuelConsumable f && f.getFuelLevel() <= 0) {
                System.out.println(v.getId() + " has empty fuel tank!");
                return;
            }

            int passengers = 0;
            if (v instanceof PassengerCarrier) {
                System.out.print("Enter passengers: ");
                passengers = Integer.parseInt(scanner.nextLine().trim());
            }

            manager.startJourney(id, distance, passengers);
            autoSaveIfActive();
        } catch (NumberFormatException e) {
            System.out.println("Invalid numeric input.");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void refuelAll() {
        System.out.print("Enter fuel amount (liters): ");
        try {
            double amt = Double.parseDouble(scanner.nextLine());
            for (Vehicle v : manager.getFleet()) {
                if (v instanceof FuelConsumable f) {
                    try {
                        f.refuel(amt);
                        System.out.println("Refueled " + v.getId() + " +" + amt + " L");
                    } catch (InvalidOperationException e) {
                        System.out.println("Skip " + v.getId() + ": " + e.getMessage());
                    }
                    
                }

            }
            autoSaveIfActive();
        } catch (NumberFormatException e) {
            System.out.println("Invalid amount entry.");
        }
    }

    private static void addVehicle() throws InvalidOperationException {
        System.out.print("Enter type (Car/Truck/Bus/Airplane/CargoShip): ");
        String type = scanner.nextLine().trim();

        System.out.print("ID: ");
        String id = scanner.nextLine().trim();
        System.out.print("Model: ");
        String model = scanner.nextLine().trim();
        System.out.print("Max Speed: ");
        double speed = Double.parseDouble(scanner.nextLine().trim());

        Vehicle v;
        switch (type.toLowerCase()) {
            case "car" -> {
                System.out.print("Num wheels: ");
                int wheels = Integer.parseInt(scanner.nextLine().trim());
                v = new Car(id, model, speed, 0, wheels);
            }
            case "truck" -> {
                System.out.print("Num wheels: ");
                int wheels = Integer.parseInt(scanner.nextLine().trim());
                v = new Truck(id, model, speed, 0, wheels);
            }
            case "bus" -> {
                System.out.print("Num wheels: ");
                int wheels = Integer.parseInt(scanner.nextLine().trim());
                v = new Bus(id, model, speed, 0, wheels);
            }
            case "airplane" -> {
                System.out.print("Max altitude: ");
                double alt = Double.parseDouble(scanner.nextLine().trim());
                v = new Airplane(id, model, speed, alt);
            }
            case "cargoship" -> {
                System.out.print("Has Sail (true/false): ");
                boolean sail = Boolean.parseBoolean(scanner.nextLine().trim());
                v = new CargoShip(id, model, speed, sail);
            }
            default -> throw new InvalidOperationException("Unknown vehicle type.");
        }

        manager.addVehicle(v);
        System.out.println(v.getClass().getSimpleName() + " " + v.getId() + " is added.");
        autoSaveIfActive();
    }

    private static void removeVehicle() throws InvalidOperationException {
        System.out.print("Enter vehicle ID to remove: ");
        String id = scanner.nextLine().trim();
        manager.removeVehicle(id);
        System.out.println("Vehicle " + id + " removed successfully.");
        autoSaveIfActive();
    }

   
       //Save / Load
     
    private static void saveFleet() {
        System.out.print("Enter filename: ");
        String fn = scanner.nextLine().trim();
        manager.saveToFile(fn);
        activeSaveFile = fn;
        System.out.println("Fleet saved to: " + fn);
    }

    private static void loadFleet() {
        System.out.print("Enter filename to load: ");
        String fn = scanner.nextLine().trim();
        manager.loadFromFile(fn);
        activeSaveFile = fn;
    }

    private static void autoSaveIfActive() {
        if (activeSaveFile != null && !activeSaveFile.isEmpty()) {
            manager.saveToFile(activeSaveFile);
        }
    }

    
       //Search / Reports
       
    private static void searchByType() {
        System.out.print("Enter class name: ");
        String type = scanner.nextLine().trim();

        Class<?> cls = switch (type.toLowerCase()) {
            case "car" -> Car.class;
            case "truck" -> Truck.class;
            case "bus" -> Bus.class;
            case "airplane" -> Airplane.class;
            case "cargoship" -> CargoShip.class;
            default -> null;
        };

        if (cls != null) {
            var results = manager.searchByType(cls);
            System.out.println("Found " + results.size() + " of type " + type + ":");
            results.forEach(Vehicle::displayInfo);
        } else {
            System.out.println("Unknown vehicle type entered.");
        }
    }

    private static void listMaintenanceNeeds() {
        var list = manager.getVehiclesNeedingMaintenance();
        if (list.isEmpty()) System.out.println("No vehicles need maintenance.");
        else list.forEach(Vehicle::displayInfo);
    }

    private static void displaySortedByModel() {
        manager.sortByModelName();
        System.out.println("\n--- Vehicles Sorted by Model ---");
        manager.getFleet().forEach(Vehicle::displayInfo);
    }

    private static void showFastestAndSlowest() {
        Vehicle fastest = manager.getFastestVehicle();
        Vehicle slowest = manager.getSlowestVehicle();
        if (fastest == null || slowest == null) {
            System.out.println("No fleet data.");
            return;
        }
        System.out.println("Fastest: " + fastest.getModel() + " (" + fastest.getMaxSpeed() + " km/h)");
        System.out.println("Slowest: " + slowest.getModel() + " (" + slowest.getMaxSpeed() + " km/h)");
    }

    private static void showDistinctModels() {
        System.out.println("\n--- Distinct Model Names ---");
        manager.showModelNames();
    }
}