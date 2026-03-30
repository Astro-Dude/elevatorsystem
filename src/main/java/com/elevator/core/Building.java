package com.elevator.core;

import java.util.ArrayList;
import java.util.List;

public class Building {
    private final List<Floor> floors;
    private final List<Elevator> elevators;
    private final int totalFloors;

    public Building(int totalFloors, List<Double> weightLimits) {
        this.totalFloors = totalFloors;
        this.floors = new ArrayList<>();
        this.elevators = new ArrayList<>();

        for (int i = 0; i < totalFloors; i++) {
            floors.add(new Floor(i));
        }

        for (int i = 0; i < weightLimits.size(); i++) {
            elevators.add(new Elevator(i, weightLimits.get(i), this));
        }
    }

    public Floor getFloor(int floorNumber) {
        return floors.get(floorNumber);
    }

    public List<Elevator> getElevators() {
        return elevators;
    }

    public Elevator getElevator(int id) {
        return elevators.get(id);
    }

    public int getTotalFloors() {
        return totalFloors;
    }

    public void setFloorMaintenance(int floorNumber, boolean maintenance) {
        floors.get(floorNumber).setUnderMaintenance(maintenance);
        if (maintenance) {
            for (Elevator elevator : elevators) {
                elevator.removeFloorFromStops(floorNumber);
            }
        }
    }
}
