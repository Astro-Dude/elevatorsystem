package com.elevator;

import com.elevator.core.Building;
import com.elevator.core.Elevator;
import com.elevator.model.Direction;
import com.elevator.model.FloorRequest;
import com.elevator.panel.InsidePanel;
import com.elevator.panel.OutsidePanel;
import com.elevator.strategy.DispatchStrategy;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class ElevatorSystem {
    private final Building building;
    private final DispatchStrategy strategy;
    private final List<OutsidePanel> outsidePanels;
    private final List<InsidePanel> insidePanels;
    private final Queue<FloorRequest> pendingRequests;

    public ElevatorSystem(Building building, DispatchStrategy strategy) {
        this.building = building;
        this.strategy = strategy;
        this.outsidePanels = new ArrayList<>();
        this.insidePanels = new ArrayList<>();
        this.pendingRequests = new LinkedList<>();

        for (int i = 0; i < building.getTotalFloors(); i++) {
            outsidePanels.add(new OutsidePanel(i, this));
        }

        for (Elevator elevator : building.getElevators()) {
            insidePanels.add(new InsidePanel(elevator));
        }
    }

    public void handleOutsideRequest(FloorRequest request) {
        int floor = request.getFloor();
        Direction dir = request.getDirection();

        if (floor < 0 || floor >= building.getTotalFloors()) {
            System.out.println("Invalid floor: " + floor);
            return;
        }
        if (floor == 0 && dir == Direction.DOWN) {
            System.out.println("Cannot go DOWN from ground floor.");
            return;
        }
        if (floor == building.getTotalFloors() - 1 && dir == Direction.UP) {
            System.out.println("Cannot go UP from top floor.");
            return;
        }
        if (building.getFloor(floor).isUnderMaintenance()) {
            System.out.println("Floor " + floor + " is under maintenance. Request ignored.");
            return;
        }

        Elevator selected = strategy.selectElevator(request, building.getElevators());
        if (selected == null) {
            pendingRequests.add(request);
            System.out.println("No available elevator for floor " + floor + ". Request queued.");
            return;
        }

        selected.addPickup(floor, dir);
        System.out.println("Elevator " + selected.getId() + " dispatched to floor " + floor
                + " (" + dir + ")");
    }

    public void step() {
        for (Elevator elevator : building.getElevators()) {
            elevator.step();
        }
        retryPendingRequests();
    }

    private void retryPendingRequests() {
        int size = pendingRequests.size();
        for (int i = 0; i < size; i++) {
            FloorRequest request = pendingRequests.poll();
            Elevator selected = strategy.selectElevator(request, building.getElevators());
            if (selected != null) {
                selected.addPickup(request.getFloor(), request.getDirection());
                System.out.println("Elevator " + selected.getId() + " dispatched to queued request: floor "
                        + request.getFloor() + " (" + request.getDirection() + ")");
            } else {
                pendingRequests.add(request);
            }
        }
    }

    public void setFloorMaintenance(int floor, boolean maintenance) {
        building.setFloorMaintenance(floor, maintenance);
        System.out.println("Floor " + floor + " maintenance: " + (maintenance ? "ON" : "OFF"));
    }

    public void updateElevatorWeight(int elevatorId, double weight) {
        building.getElevator(elevatorId).updateWeight(weight);
    }

    public OutsidePanel getOutsidePanel(int floor) {
        return outsidePanels.get(floor);
    }

    public InsidePanel getInsidePanel(int elevatorId) {
        return insidePanels.get(elevatorId);
    }

    public Building getBuilding() {
        return building;
    }

    public void printStatus() {
        for (Elevator e : building.getElevators()) {
            System.out.println("Elevator " + e.getId()
                    + " | Floor: " + e.getCurrentFloor()
                    + " | State: " + e.getState()
                    + " | Door: " + (e.isDoorOpen() ? "OPEN" : "CLOSED")
                    + " | Weight: " + e.getCurrentWeight() + "/" + e.getWeightLimit() + "kg"
                    + (e.isAlarmActive() ? " | ALARM" : "")
                    + (e.isOverweight() ? " | OVERWEIGHT" : ""));
        }
    }
}
