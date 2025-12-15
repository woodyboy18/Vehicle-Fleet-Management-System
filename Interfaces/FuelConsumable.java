package Interfaces;

import Exceptions.InvalidOperationException;
import Exceptions.InsufficientFuelException;

public interface FuelConsumable {

    void refuel(double amount) throws InvalidOperationException;

    double getFuelLevel();

    double consumeFuel(double distance) throws InsufficientFuelException, InvalidOperationException;
}
