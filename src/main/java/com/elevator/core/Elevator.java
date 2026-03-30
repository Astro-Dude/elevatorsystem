package com.elevator.core;

import com.elevator.model.Direction;
import com.elevator.model.ElevatorState;
import com.elevator.model.WeightStatus;

import java.util.Collections;
import java.util.TreeSet;

public class Elevator {
    private final int id;
    private int currentFloor;
    private ElevatorState state;
    private double currentWeight;
    private final double weightLimit;
    private boolean doorOpen;
    private boolean alarmActive;
    private boolean overweightAlarm;
    private final TreeSet<Integer> upStops;
    private final TreeSet<Integer> downStops;
    private final Building building;

    public Elevator(int id, double weightLimit, Building building) {
        this.id = id;
        this.currentFloor = 0;
        this.state = ElevatorState.IDLE;
        this.currentWeight = 0;
        this.weightLimit = weightLimit;
        this.doorOpen = false;
        this.alarmActive = false;
        this.overweightAlarm = false;
        this.upStops = new TreeSet<>();
        this.downStops = new TreeSet<>(Collections.reverseOrder());
        this.building = building;
    }

    public void addDestination(int floor) {
        if (state == ElevatorState.MAINTENANCE || alarmActive) return;
        if (floor < 0 || floor >= building.getTotalFloors()) return;
        if (building.getFloor(floor).isUnderMaintenance()) return;

        if (floor == currentFloor) {
            openDoor();
            return;
        }

        if (floor > currentFloor) {
            upStops.add(floor);
        } else {
            downStops.add(floor);
        }

        if (state == ElevatorState.IDLE) {
            state = floor > currentFloor ? ElevatorState.UP : ElevatorState.DOWN;
        }
    }

    public void addPickup(int floor, Direction direction) {
        if (state == ElevatorState.MAINTENANCE || alarmActive) return;
        if (floor < 0 || floor >= building.getTotalFloors()) return;
        if (building.getFloor(floor).isUnderMaintenance()) return;

        if (direction == Direction.UP) {
            upStops.add(floor);
        } else {
            downStops.add(floor);
        }

        if (state == ElevatorState.IDLE) {
            if (floor > currentFloor) {
                state = ElevatorState.UP;
            } else if (floor < currentFloor) {
                state = ElevatorState.DOWN;
            } else {
                state = direction == Direction.UP ? ElevatorState.UP : ElevatorState.DOWN;
            }
        }
    }

    public void step() {
        if (state == ElevatorState.MAINTENANCE || state == ElevatorState.IDLE || alarmActive || overweightAlarm) {
            return;
        }

        if (state == ElevatorState.UP) {
            currentFloor++;
            if (upStops.contains(currentFloor)) {
                upStops.remove(currentFloor);
                openDoor();
            }
            if (upStops.isEmpty()) {
                if (!downStops.isEmpty()) {
                    state = ElevatorState.DOWN;
                } else {
                    state = ElevatorState.IDLE;
                }
            }
        } else if (state == ElevatorState.DOWN) {
            currentFloor--;
            if (downStops.contains(currentFloor)) {
                downStops.remove(currentFloor);
                openDoor();
            }
            if (downStops.isEmpty()) {
                if (!upStops.isEmpty()) {
                    state = ElevatorState.UP;
                } else {
                    state = ElevatorState.IDLE;
                }
            }
        }
    }

    public WeightStatus updateWeight(double newWeight) {
        this.currentWeight = newWeight;
        if (currentWeight > weightLimit) {
            overweightAlarm = true;
            openDoor();
            System.out.println("Elevator " + id + ": OVERWEIGHT! Current: " + currentWeight + "kg, Limit: " + weightLimit + "kg");
            return WeightStatus.OVERWEIGHT;
        }
        overweightAlarm = false;
        return WeightStatus.OK;
    }

    public void pressAlarm() {
        alarmActive = true;
        state = ElevatorState.MAINTENANCE;
        openDoor();
        System.out.println("Elevator " + id + ": ALARM ACTIVATED on floor " + currentFloor);
    }

    public void resetAlarm() {
        alarmActive = false;
        if (!upStops.isEmpty()) {
            state = ElevatorState.UP;
        } else if (!downStops.isEmpty()) {
            state = ElevatorState.DOWN;
        } else {
            state = ElevatorState.IDLE;
        }
        System.out.println("Elevator " + id + ": Alarm reset by operator");
    }

    public void openDoor() {
        doorOpen = true;
    }

    public void closeDoor() {
        if (overweightAlarm) {
            System.out.println("Elevator " + id + ": Cannot close door - overweight!");
            return;
        }
        if (alarmActive) {
            System.out.println("Elevator " + id + ": Cannot close door - alarm active!");
            return;
        }
        doorOpen = false;
    }

    public void removeFloorFromStops(int floor) {
        upStops.remove(floor);
        downStops.remove(floor);
    }

    public int distanceTo(int floor, Direction direction) {
        if (state == ElevatorState.IDLE) {
            return Math.abs(currentFloor - floor);
        }

        if (state == ElevatorState.UP) {
            if (floor >= currentFloor && direction == Direction.UP) {
                return floor - currentFloor;
            }
            int topFloor = upStops.isEmpty() ? currentFloor : upStops.last();
            if (direction == Direction.DOWN) {
                return (topFloor - currentFloor) + (topFloor - floor);
            }
            int bottomFloor = downStops.isEmpty() ? topFloor : downStops.first();
            return (topFloor - currentFloor) + (topFloor - bottomFloor) + (floor - bottomFloor);
        }

        if (state == ElevatorState.DOWN) {
            if (floor <= currentFloor && direction == Direction.DOWN) {
                return currentFloor - floor;
            }
            int bottomFloor = downStops.isEmpty() ? currentFloor : downStops.first();
            if (direction == Direction.UP) {
                return (currentFloor - bottomFloor) + (floor - bottomFloor);
            }
            int topFloor = upStops.isEmpty() ? bottomFloor : upStops.last();
            return (currentFloor - bottomFloor) + (topFloor - bottomFloor) + (topFloor - floor);
        }

        return Integer.MAX_VALUE;
    }

    public int getId() {
        return id;
    }

    public int getCurrentFloor() {
        return currentFloor;
    }

    public ElevatorState getState() {
        return state;
    }

    public double getCurrentWeight() {
        return currentWeight;
    }

    public double getWeightLimit() {
        return weightLimit;
    }

    public boolean isDoorOpen() {
        return doorOpen;
    }

    public boolean isAlarmActive() {
        return alarmActive;
    }

    public boolean isOverweight() {
        return overweightAlarm;
    }

    public TreeSet<Integer> getUpStops() {
        return upStops;
    }

    public TreeSet<Integer> getDownStops() {
        return downStops;
    }
}
