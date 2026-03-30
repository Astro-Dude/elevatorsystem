package com.elevator.strategy;

import com.elevator.core.Elevator;
import com.elevator.model.ElevatorState;
import com.elevator.model.FloorRequest;

import java.util.List;

public class NearestElevatorStrategy implements DispatchStrategy {

    @Override
    public Elevator selectElevator(FloorRequest request, List<Elevator> elevators) {
        Elevator best = null;
        int bestDistance = Integer.MAX_VALUE;

        for (Elevator elevator : elevators) {
            if (elevator.getState() == ElevatorState.MAINTENANCE || elevator.isAlarmActive()) {
                continue;
            }

            int distance = elevator.distanceTo(request.getFloor(), request.getDirection());
            if (distance < bestDistance || (distance == bestDistance && best != null && elevator.getId() < best.getId())) {
                bestDistance = distance;
                best = elevator;
            }
        }

        return best;
    }
}
