Fleet Highway Simulation System

Name: Mohammad Kashif
Course: AP-M2025 Assignment 3


1. Overview

A Java-based multithreaded vehicle simulation system with a Swing GUI, demonstrating:

Vehicle movement (Car, Truck, Bus)

Fuel consumption & refueling

Thread control (start, pause, resume, stop)

Shared highway distance counter

Race condition + synchronization fix

Real-time GUI updates (via Swing Timer)

This assignment extends the earlier OOP vehicle hierarchy into a concurrent simulation using:

Threads

Shared resources

Synchronization

GUI interaction

Event Dispatch Thread (EDT)

MVC-style design

Key Java Concepts Demonstrated

Inheritance & Hierarchy
Vehicle → LandVehicle → (Car, Truck, Bus)

Interfaces
FuelConsumable, PassengerCarrier, CargoCarrier, Maintainable

Multithreading
Thread creation, pausing, resuming, stopping

Race Conditions & Synchronization

Swing GUI
Buttons, dialogs, dynamic panels, timers

Custom Exceptions
InvalidOperationException, InsufficientFuelException, OverloadException

2. Project Structure (VS Code-Friendly)
FleetHighwaySimulation/
│
├── MainGUI.java                 ← Entry point (VS Code → Run)
│
├── Fleet/
│   └── FleetManager.java        ← Adds vehicles, returns list to GUI
│
├── Vehicles/
│   ├── Vehicle.java
│   ├── LandVehicle.java
│   ├── Car.java
│   ├── Truck.java
│   └── Bus.java
│
├── Simulation/
│   ├── VehicleThread.java       ← Thread for each vehicle  
│   ├── SimulationController.java
│   └── HighwayCounter.java      ← Shared counter (sync/unsync)
│
├── GUI/
│   └── SimulatorGUI.java        ← Full Swing interface
│
├── Interfaces/
│   ├── FuelConsumable.java
│   ├── CargoCarrier.java
│   ├── PassengerCarrier.java
│   └── Maintainable.java
│
└── Exceptions/
    ├── InvalidOperationException.java
    ├── InsufficientFuelException.java
    └── OverloadException.java

3. How to Compile and Run (VS Code)
✔ Using VS Code Terminal

Compile:

javac MainGUI.java


Run:

java MainGUI

✔ What happens on startup

Program automatically:

Creates a Car (C001)

Creates a Truck (T001)

Creates a Bus (B001)

Launches the Simulator GUI

All vehicles start with 0 fuel (paused immediately)

4. GUI Overview
Buttons
Button	Function
Start	Starts all VehicleThreads (pause instantly if no fuel)
Pause	Pauses all threads
Resume	Resumes all threads (after fueling)
Stop	Stops simulation
Refuel Vehicle	Popup → enter ID & fuel amount
Display

Top: Highway Distance (shared counter)

Center: Live vehicle stats (ID, mileage, fuel)

Bottom: Controls

GUI updates every 1 second using a javax.swing.Timer on the EDT.

5. Thread Simulation and Controls

Each vehicle runs on its own thread:

VehicleThread → loop:
    if !paused:
         move(1 km)
         consume fuel
         HighwayCounter.increment()
    sleep(1000 ms)

Thread Control Flow

startSimulation() – creates and starts all vehicle threads

pauseSimulation() – sets paused = true

resumeSimulation() – sets paused = false

stopSimulation() – ends the threads using running = false

The GUI never touches threads directly → all actions go through SimulationController (clean MVC).

6. Race Condition & Synchronization Fix
The Problem

HighwayCounter.increment() is shared by all three threads.

❌ Unsynchronized version had:

public static void increment() {
    highwayDistance++;
}


This caused lost updates like:

Expected total: 66 km

Unsynchronized GUI showed: 65 km

Because ++ is not atomic.

The Fix
public synchronized static void increment() {
    highwayDistance++;
}


✔ Ensures only one thread updates highway distance at any moment.
✔ Prevents overwriting values.

Observed Output Differences
Mode	Highway Counter	Console Logs	Thread Interleaving
Unsynchronized	1–3 km missing	Mixed / overlapping	High disorder
Synchronized	Perfect count	Clean Car → Bus → Truck order	Very stable
7. GUI Thread Safety (EDT)

Swing requires all GUI operations to run on the Event Dispatch Thread.

This project is 100% EDT-safe because:

✔ GUI updates are made only inside Swing Timer
✔ Worker threads (VehicleThread) update only model objects, not GUI
✔ No direct thread–GUI interaction
✔ All JComponents updated from EDT

This prevents:

Crashes

Deadlocks

UI flicker

Stuttering animations

8. Testing and Verification
Manual Tests Performed

Start without fuel → threads pause correctly

Add fuel via GUI → resume works

Mileage increments consistently

Shared counter matches logs

Synchronization affects counter accuracy

Maintains correct behavior even with long runs (2L fuel)

Synchronization Results

Unsynchronized (2L): GUI = 65 km

Synchronized (2L): GUI = 66 km

Clear race condition demonstrated.

Vehicle Behavior Verified

Car: 15 km/L

Bus: 10 km/L

Truck: 8 km/L

Fuel & Odometer display match movement logs

GUI matches backend values

9. Conclusion

The Fleet Highway Simulation successfully demonstrates:

✔ Full OOP architecture
✔ True multithreading with pause/resume
✔ Shared resource access & race conditions
✔ Proper use of synchronized to fix data corruption
✔ Safe, real-time GUI using Swing and EDT
✔ Clean software structure (MVC)
✔ Complete student-level understanding of concurrency