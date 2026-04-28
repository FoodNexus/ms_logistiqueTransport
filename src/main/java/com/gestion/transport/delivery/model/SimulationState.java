package com.gestion.transport.delivery.model;

import java.util.List;

public class SimulationState {
    private Long deliveryRequestId;
    private Long vehicleId;
    private List<double[]> routeCoordinates;
    private int currentStep;
    private boolean completed;

    public SimulationState(Long deliveryRequestId, Long vehicleId, List<double[]> routeCoordinates) {
        this.deliveryRequestId = deliveryRequestId;
        this.vehicleId = vehicleId;
        this.routeCoordinates = routeCoordinates;
        this.currentStep = 0;
        this.completed = false;
    }

    public Long getDeliveryRequestId() {
        return deliveryRequestId;
    }

    public Long getVehicleId() {
        return vehicleId;
    }

    public List<double[]> getRouteCoordinates() {
        return routeCoordinates;
    }

    public int getCurrentStep() {
        return currentStep;
    }

    public void incrementStep() {
        this.currentStep++;
        if (this.currentStep >= this.routeCoordinates.size()) {
            this.completed = true;
        }
    }

    public boolean isCompleted() {
        return completed;
    }
    
    public double[] getCurrentCoordinate() {
        if (this.currentStep < this.routeCoordinates.size()) {
            return this.routeCoordinates.get(this.currentStep);
        }
        return this.routeCoordinates.get(this.routeCoordinates.size() - 1); // Return last if over
    }
}
