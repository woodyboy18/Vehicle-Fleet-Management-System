package Fleet;

import Vehicles.*;
import Interfaces.*;
import Exceptions.*;

import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * FleetManager
 * -------------
 * Handles all fleet operations, Collection management, sorting,
 * data analysis, and CSV save/load for Assignment 2.
 */
public class FleetManager {

   
       //COLLECTION DECLARATIONS
       

    private List<Vehicle> fleet = new ArrayList<>();
    private Set<String> vehicleIds = new HashSet<>();
    private TreeSet<String> modelNames = new TreeSet<>();


    
       //BASIC OPERATIONS
      

    public void addVehicle(Vehicle v) throws InvalidOperationException {
        if (v == null)
            throw new InvalidOperationException("Cannot add a null vehicle.");
        if (!vehicleIds.add(v.getId()))
            throw new InvalidOperationException("Duplicate vehicle ID: " + v.getId());

        modelNames.add(v.getModel());
        fleet.add(v);
        System.out.println("Added " + v.getClass().getSimpleName() + " (" + v.getId() + ")");
    }

    public void removeVehicle(String id) throws InvalidOperationException {
        Vehicle target = fleet.stream()
                .filter(v -> v.getId().equalsIgnoreCase(id))
                .findFirst()
                .orElseThrow(() -> new InvalidOperationException("Vehicle not found: " + id));

        fleet.remove(target);
        vehicleIds.remove(id);
        modelNames.remove(target.getModel());
        System.out.println("Removed vehicle with ID " + id);
    }


    
       //JOURNEYS
       

    public void startJourney(String vehicleId, double distance, int passengers)
            throws InvalidOperationException, InsufficientFuelException {

        Vehicle v = fleet.stream()
                .filter(x -> x.getId().equalsIgnoreCase(vehicleId))
                .findFirst()
                .orElseThrow(() -> new InvalidOperationException("Vehicle not found: " + vehicleId));

        if (v instanceof FuelConsumable f && f.getFuelLevel() <= 0)
            throw new InsufficientFuelException(v.getId() + " cannot move: Fuel tank is empty!");

        if (v instanceof PassengerCarrier pc && passengers > 0) {
            try {
                pc.boardPassengers(passengers);
            } catch (OverloadException | InvalidOperationException e) {
                throw new InvalidOperationException("Passenger boarding failed: " + e.getMessage());
            }
        }

        v.move(distance);
        System.out.println(v.getId() + " completed journey of " + distance + " km.");
    }


    
       //MAINTENANCE
       

    public void maintainAll() {
        for (Vehicle v : fleet) {
            if (v instanceof Maintainable m && m.needsMaintenance()) {
                m.performMaintenance();
            }
        }
    }

    public List<Vehicle> getVehiclesNeedingMaintenance() {
        return fleet.stream()
                .filter(v -> (v instanceof Maintainable m) && m.needsMaintenance())
                .collect(Collectors.toList());
    }


   
       //SEARCH / ANALYSIS / SORTING
     

    public List<Vehicle> searchByType(Class<?> type) {
        return fleet.stream()
                .filter(type::isInstance)
                .collect(Collectors.toList());
    }

    public String generateReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n=== Fleet Report ===\n");
        sb.append("Total vehicles: ").append(fleet.size()).append("\n");

        Map<String, Long> byType = fleet.stream()
                .collect(Collectors.groupingBy(v -> v.getClass().getSimpleName(), Collectors.counting()));
        sb.append("Count by type: ").append(byType).append("\n");

        double avgEff = fleet.stream()
                .mapToDouble(Vehicle::calculateFuelEfficiency)
                .filter(e -> e > 0)
                .average().orElse(0.0);
        sb.append(String.format("Average efficiency: %.2f km/l%n", avgEff));

        double totalMileage = fleet.stream().mapToDouble(Vehicle::getCurrentMileage).sum();
        sb.append(String.format("Total mileage: %.2f km%n", totalMileage));

        List<String> needMaint = getVehiclesNeedingMaintenance().stream()
                .map(Vehicle::getId).toList();
        sb.append("Needs maintenance: ").append(needMaint).append("\n");

        return sb.toString();
    }

    public void displaySortedByEfficiency() {
        fleet.stream()
                .sorted(Comparator.comparingDouble(Vehicle::calculateFuelEfficiency))
                .forEach(v -> System.out.printf("%s (%s): %.2f km/l%n",
                        v.getId(), v.getModel(), v.calculateFuelEfficiency()));
    }

    public void sortByModelName() {
        fleet.sort(Comparator.comparing(Vehicle::getModel, String.CASE_INSENSITIVE_ORDER));
    }

    public void showModelNames() {
        System.out.println("Distinct Models (" + modelNames.size() + "): " + modelNames);
    }

    public Vehicle getFastestVehicle() {
        return fleet.isEmpty() ? null :
                Collections.max(fleet, Comparator.comparingDouble(Vehicle::getMaxSpeed));
    }

    public Vehicle getSlowestVehicle() {
        return fleet.isEmpty() ? null :
                Collections.min(fleet, Comparator.comparingDouble(Vehicle::getMaxSpeed));
    }


    
    //   FILE I/O (SAVE / LOAD)
     

    private String csvFor(Vehicle v) {
        String t = v.getClass().getSimpleName();

        if (v instanceof Car c) {
            return String.join(",", t, c.getId(), c.getModel(),
                    String.valueOf(c.getMaxSpeed()),
                    String.valueOf(c.getCurrentMileage()),
                    String.valueOf(c.getFuelLevel()));
        } else if (v instanceof Truck tr) {
            return String.join(",", t, tr.getId(), tr.getModel(),
                    String.valueOf(tr.getMaxSpeed()),
                    String.valueOf(tr.getCurrentMileage()),
                    String.valueOf(tr.getFuelLevel()));
        } else if (v instanceof Bus b) {
            return String.join(",", t, b.getId(), b.getModel(),
                    String.valueOf(b.getMaxSpeed()),
                    String.valueOf(b.getCurrentMileage()),
                    String.valueOf(b.getFuelLevel()));
        } else if (v instanceof Airplane a) {
            return String.join(",", t, a.getId(), a.getModel(),
                    String.valueOf(a.getMaxSpeed()),
                    String.valueOf(a.getCurrentMileage()),
                    String.valueOf(a.getFuelLevel()));
        } else if (v instanceof CargoShip cs) {
            return String.join(",", t, cs.getId(), cs.getModel(),
                    String.valueOf(cs.getMaxSpeed()),
                    String.valueOf(cs.getCurrentMileage()),
                    String.valueOf(cs.getFuelLevel()));
        }
        return "";
    }

    public void saveToFile(String filename) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {
            for (Vehicle v : fleet) pw.println(csvFor(v));
            System.out.println("Fleet saved to file: " + filename);
        } catch (IOException e) {
            System.out.println("Error saving fleet: " + e.getMessage());
        }
    }

    // Load fleet safely from CSV and show all loaded vehicles afterwards 
    public void loadFromFile(String filename) {
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            List<Vehicle> loaded = new ArrayList<>();
            String line;

            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] parts = line.split(",");
                for (int i = 0; i < parts.length; i++) {
                    parts[i] = parts[i].trim();
                }

                if (parts.length < 6) {
                    System.out.println("Skipping malformed line: " + line);
                    continue;
                }

                try {
                    String type = parts[0].toLowerCase();
                    double speed = Double.parseDouble(parts[3]);
                    double mileage = Double.parseDouble(parts[4]);
                    double fuel = Double.parseDouble(parts[5]);

                    switch (type) {
                        case "car" -> {
                            Car c = new Car(parts[1], parts[2], speed, mileage, 4);
                            if (fuel > 0) c.refuel(fuel);
                            loaded.add(c);
                        }
                        case "truck" -> {
                            Truck t = new Truck(parts[1], parts[2], speed, mileage, 6);
                            if (fuel > 0) t.refuel(fuel);
                            loaded.add(t);
                        }
                        case "bus" -> {
                            Bus b = new Bus(parts[1], parts[2], speed, mileage, 6);
                            if (fuel > 0) b.refuel(fuel);
                            loaded.add(b);
                        }
                        case "airplane" -> {
                            Airplane a = new Airplane(parts[1], parts[2], speed, 12000);
                            if (fuel > 0) a.refuel(fuel);
                            loaded.add(a);
                        }
                        case "cargoship" -> {
                            CargoShip cs = new CargoShip(parts[1], parts[2], speed, false);
                            if (fuel > 0) cs.refuel(fuel);
                            loaded.add(cs);
                        }
                        default -> System.out.println("Unknown type: " + type);
                    }
                } catch (Exception e) {
                    System.out.println("Skipping bad line (" + e.getMessage() + ")");
                }
            }

            this.fleet = loaded;
            vehicleIds.clear();
            modelNames.clear();
            for (Vehicle v : loaded) {
                vehicleIds.add(v.getId());
                modelNames.add(v.getModel());
            }

            System.out.println("\nFleet loaded successfully from: " + filename +
                    " (" + fleet.size() + " vehicles)");

            // show all loaded vehicles immediately
            System.out.println("\n--- Vehicles Loaded ---");
            for (Vehicle v : fleet) {
                v.displayInfo();
            }
            System.out.println("-----------------------\n");

        } catch (IOException e) {
            System.out.println("Error loading file: " + e.getMessage());
        }
    }

    
       //ACCESSOR
     
    public List<Vehicle> getFleet() {
        return fleet;
    }
}