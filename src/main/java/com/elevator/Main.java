package com.elevator;

import com.elevator.core.Building;
import com.elevator.strategy.NearestElevatorStrategy;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        Building building = new Building(10, List.of(700.0, 500.0, 800.0));
        ElevatorSystem system = new ElevatorSystem(building, new NearestElevatorStrategy());

        System.out.println("=== Initial State ===");
        system.printStatus();

        System.out.println("\n=== Outside Request: Floor 5 UP ===");
        system.getOutsidePanel(5).pressUp();
        system.printStatus();

        System.out.println("\n=== Stepping 5 times ===");
        for (int i = 0; i < 5; i++) {
            system.step();
            System.out.println("-- Step " + (i + 1) + " --");
            system.printStatus();
        }

        System.out.println("\n=== Inside Panel: Elevator 0 -> Floor 8 ===");
        system.getInsidePanel(0).pressFloor(8);
        for (int i = 0; i < 4; i++) {
            system.step();
        }
        System.out.println("After 4 steps:");
        system.printStatus();

        System.out.println("\n=== Outside Request: Floor 3 DOWN (while Elevator 0 is going up) ===");
        system.getOutsidePanel(3).pressDown();
        system.printStatus();

        System.out.println("\n=== Overweight Test: Elevator 1 ===");
        system.updateElevatorWeight(1, 600.0);
        system.printStatus();
        System.out.println("-- Adding more weight (over 500kg limit) --");
        system.updateElevatorWeight(1, 550.0);
        system.printStatus();
        System.out.println("-- Removing weight --");
        system.updateElevatorWeight(1, 300.0);
        system.getInsidePanel(1).pressClose();
        system.printStatus();

        System.out.println("\n=== Alarm Test: Elevator 2 ===");
        system.getInsidePanel(2).pressAlarm();
        system.printStatus();
        System.out.println("-- Operator resets alarm --");
        building.getElevator(2).resetAlarm();
        system.printStatus();

        System.out.println("\n=== Floor Maintenance: Floor 7 ===");
        system.setFloorMaintenance(7, true);
        System.out.println("-- Trying to send elevator to floor 7 --");
        system.getInsidePanel(0).pressFloor(7);
        system.getOutsidePanel(7).pressUp();
        system.printStatus();

        System.out.println("\n=== Removing maintenance from floor 7 ===");
        system.setFloorMaintenance(7, false);
        system.getInsidePanel(0).pressFloor(7);
        system.printStatus();

        System.out.println("\n=== Edge Case: DOWN on ground floor ===");
        system.getOutsidePanel(0).pressDown();

        System.out.println("\n=== Edge Case: UP on top floor ===");
        system.getOutsidePanel(9).pressUp();

        System.out.println("\n=== Edge Case: Press current floor (Elevator 2 at floor 0) ===");
        system.getInsidePanel(2).pressFloor(0);
        system.printStatus();

        System.out.println("\n=== Edge Case: All elevators in alarm, outside request queued ===");
        system.getInsidePanel(0).pressAlarm();
        system.getInsidePanel(1).pressAlarm();
        system.getInsidePanel(2).pressAlarm();
        system.getOutsidePanel(4).pressUp();
        system.printStatus();

        System.out.println("\n-- Reset elevator 0, queued request should dispatch --");
        building.getElevator(0).resetAlarm();
        system.step();
        system.printStatus();

        System.out.println("\n=== Edge Case: Alarm reset with pending stops ===");
        building.getElevator(1).resetAlarm();
        system.getInsidePanel(1).pressFloor(5);
        system.getInsidePanel(1).pressAlarm();
        System.out.println("-- Elevator 1 has stop at 5, alarm active --");
        system.printStatus();
        System.out.println("-- Try closing door during alarm --");
        system.getInsidePanel(1).pressClose();
        System.out.println("-- Reset alarm, should resume to floor 5 --");
        building.getElevator(1).resetAlarm();
        system.printStatus();
    }
}
