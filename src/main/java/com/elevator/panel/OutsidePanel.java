package com.elevator.panel;

import com.elevator.ElevatorSystem;
import com.elevator.model.Direction;
import com.elevator.model.FloorRequest;

public class OutsidePanel {
    private final int floor;
    private final ElevatorSystem system;

    public OutsidePanel(int floor, ElevatorSystem system) {
        this.floor = floor;
        this.system = system;
    }

    public void pressUp() {
        system.handleOutsideRequest(new FloorRequest(floor, Direction.UP));
    }

    public void pressDown() {
        system.handleOutsideRequest(new FloorRequest(floor, Direction.DOWN));
    }

    public int getFloor() {
        return floor;
    }
}
