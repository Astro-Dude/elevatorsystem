package com.elevator.panel;

import com.elevator.core.Elevator;

public class InsidePanel {
    private final Elevator elevator;

    public InsidePanel(Elevator elevator) {
        this.elevator = elevator;
    }

    public void pressFloor(int floor) {
        elevator.addDestination(floor);
    }

    public void pressOpen() {
        elevator.openDoor();
    }

    public void pressClose() {
        elevator.closeDoor();
    }

    public void pressAlarm() {
        elevator.pressAlarm();
    }

    public Elevator getElevator() {
        return elevator;
    }
}
