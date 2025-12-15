package GUI;

import javax.swing.*;
import java.awt.*;
import Simulation.*;
import Fleet.FleetManager;
import Vehicles.Vehicle;
import Interfaces.FuelConsumable;

public class SimulatorGUI extends JFrame {

    private FleetManager fleetManager;
    private SimulationController controller;

    private JLabel highwayLabel;
    private JPanel vehiclePanel;
    private Timer guiTimer;

    public SimulatorGUI(FleetManager fm) {

        this.fleetManager = fm;
        this.controller = new SimulationController(fm);

        setTitle("Fleet Highway Simulator");
        setSize(650, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // TOP: shared highway counter
        highwayLabel = new JLabel("Highway Distance: 0 km", SwingConstants.CENTER);
        highwayLabel.setFont(new Font("Arial", Font.BOLD, 22));
        add(highwayLabel, BorderLayout.NORTH);

        // CENTER: vehicle info panel
        vehiclePanel = new JPanel();
        vehiclePanel.setLayout(new GridLayout(0, 1));   // dynamic rows
        add(vehiclePanel, BorderLayout.CENTER);

        refreshVehicleLabels();

        // BOTTOM BUTTONS
        JPanel buttons = new JPanel();

        JButton startUnsyncBtn = new JButton("Start (Unsync)");
        JButton startSyncBtn = new JButton("Start (Sync)");
        JButton pauseBtn = new JButton("Pause");
        JButton resumeBtn = new JButton("Resume");
        JButton stopBtn = new JButton("Stop");
        JButton refuelBtn = new JButton("Refuel Vehicle");

        // Start in UNSYNCHRONISED mode – counter is not protected, so lost updates may occur
        startUnsyncBtn.addActionListener(e -> controller.startSimulation(false));

        // Start in SYNCHRONISED mode – counter uses "synchronized" so no lost updates
        startSyncBtn.addActionListener(e -> controller.startSimulation(true));

        pauseBtn.addActionListener(e -> controller.pauseSimulation());
        resumeBtn.addActionListener(e -> controller.resumeSimulation());
        stopBtn.addActionListener(e -> controller.stopSimulation());
        refuelBtn.addActionListener(e -> refuelVehicleDialog());

        buttons.add(startUnsyncBtn);
        buttons.add(startSyncBtn);
        buttons.add(pauseBtn);
        buttons.add(resumeBtn);
        buttons.add(stopBtn);
        buttons.add(refuelBtn);

        add(buttons, BorderLayout.SOUTH);

        // GUI REFRESH TIMER
        guiTimer = new Timer(1000, e -> updateDisplay());
        guiTimer.start();

        setVisible(true);
    }

    // ────────────────────────────────────────────────────────────────
    // REFUEL VEHICLE DIALOG
    // ────────────────────────────────────────────────────────────────
    private void refuelVehicleDialog() {

        String vehicleId = JOptionPane.showInputDialog(
                this, "Enter Vehicle ID to refuel:");

        if (vehicleId == null || vehicleId.trim().isEmpty()) return;

        String fuelStr = JOptionPane.showInputDialog(
                this, "Enter fuel amount (liters):");

        if (fuelStr == null || fuelStr.trim().isEmpty()) return;

        try {
            double amount = Double.parseDouble(fuelStr);

            // Search running threads
            for (VehicleThread vt : controller.getThreads()) {
                Vehicle v = vt.getVehicle();

                if (v.getId().trim().equalsIgnoreCase(vehicleId.trim()) &&
                        v instanceof FuelConsumable f) {

                    f.refuel(amount);

                    JOptionPane.showMessageDialog(this,
                            v.getId() + " refueled.");
                    return;
                }
            }

            // Not started → search static fleet
            for (Vehicle v : fleetManager.getFleet()) {
                if (v.getId().trim().equalsIgnoreCase(vehicleId.trim()) &&
                        v instanceof FuelConsumable f) {

                    f.refuel(amount);

                    JOptionPane.showMessageDialog(this,
                            v.getId() + " refueled.");
                    return;
                }
            }

            JOptionPane.showMessageDialog(this,
                    "Vehicle not found or not fuel-based.");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid fuel amount!");
        }
    }

    // ────────────────────────────────────────────────────────────────
    // UPDATE VEHICLE LABEL PANEL
    // ────────────────────────────────────────────────────────────────
    private void refreshVehicleLabels() {

        vehiclePanel.removeAll();

        for (Vehicle v : fleetManager.getFleet()) {

            double fuel = (v instanceof FuelConsumable f ? f.getFuelLevel() : 0);

            // ⭐ FIX: SHOW 0.0 if fuel < 0.1
            if (fuel < 0.1) fuel = 0;

            JLabel lbl = new JLabel(
                    v.getId() +
                    " | Mileage: " + v.getCurrentMileage() +
                    " | Fuel: " + String.format("%.0f", fuel)
            );

            lbl.setFont(new Font("Arial", Font.PLAIN, 16));
            vehiclePanel.add(lbl);
        }

        vehiclePanel.revalidate();
        vehiclePanel.repaint();
    }

    // ────────────────────────────────────────────────────────────────
    // REFRESH GUI EVERY SECOND
    // ────────────────────────────────────────────────────────────────
    private void updateDisplay() {
        int highway = controller.getHighwayDistance();
        double total = controller.getTotalVehicleDistance();
        double diff = total - highway;
        String modeText = controller.isSynchronizedMode() ? "SYNCHRONISED" : "UNSYNCHRONISED";

        highwayLabel.setText(String.format(
                "Mode: %s | Highway Counter: %d km | Vehicles Total: %.0f km | Difference: %.0f km",
                modeText, highway, total, diff));

        // Only start logging summary WHILE the simulation is actually running.
        // When all vehicle threads have finished (e.g., all out of fuel), logging stops.
        if (controller.hasActiveSimulation()) {
            System.out.printf("[GUI LOG] Mode=%s, Highway=%d km, Vehicles=%.0f km, Diff=%.0f km%n",
                    modeText, highway, total, diff);
        }

        refreshVehicleLabels();
    }
}
