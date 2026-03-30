package com.elevator.strategy;

import com.elevator.core.Elevator;
import com.elevator.model.FloorRequest;

import java.util.List;

public interface DispatchStrategy {
    Elevator selectElevator(FloorRequest request, List<Elevator> elevators);
}
