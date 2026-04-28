package com.gestion.transport.delivery.service;

import com.gestion.transport.common.exception.BusinessException;
import com.gestion.transport.common.exception.ResourceNotFoundException;
import com.gestion.transport.delivery.model.DeliveryRequest;
import com.gestion.transport.delivery.model.DeliveryRequestStatus;
import com.gestion.transport.delivery.model.SimulationState;
import com.gestion.transport.delivery.repository.DeliveryRequestRepository;
import com.gestion.transport.vehicle.model.Vehicle;
import com.gestion.transport.vehicle.model.VehicleStatus;
import com.gestion.transport.vehicle.repository.VehicleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class VehicleTrackingSimulationService {

    private static final Logger log = LoggerFactory.getLogger(VehicleTrackingSimulationService.class);
    
    // Total steps to simulate a full route
    private static final int ROUTE_STEPS = 20;

    private final DeliveryRequestRepository deliveryRequestRepository;
    private final VehicleRepository vehicleRepository;

    // In-memory thread-safe state: deliveryRequestId -> SimulationState
    private final ConcurrentHashMap<Long, SimulationState> activeSimulations = new ConcurrentHashMap<>();

    public VehicleTrackingSimulationService(
            DeliveryRequestRepository deliveryRequestRepository,
            VehicleRepository vehicleRepository) {
        this.deliveryRequestRepository = deliveryRequestRepository;
        this.vehicleRepository = vehicleRepository;
    }

    @Transactional
    public void startSimulation(Long deliveryRequestId) {
        if (activeSimulations.containsKey(deliveryRequestId)) {
            throw new BusinessException("Simulation is already running for delivery " + deliveryRequestId);
        }

        DeliveryRequest request = deliveryRequestRepository.findById(deliveryRequestId)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery request not found"));

        if (request.getAssignedVehicleId() == null) {
            throw new BusinessException("Cannot start simulation: No vehicle assigned.");
        }

        // Use default coordinates if missing, to prevent simulation from silently failing
        double pLat = request.getPickupLatitude() != null ? request.getPickupLatitude() : 36.8065;
        double pLng = request.getPickupLongitude() != null ? request.getPickupLongitude() : 10.1815;
        double dLat = request.getDeliveryLatitude() != null ? request.getDeliveryLatitude() : 36.85;
        double dLng = request.getDeliveryLongitude() != null ? request.getDeliveryLongitude() : 10.20;

        Vehicle vehicle = vehicleRepository.findById(request.getAssignedVehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Assigned vehicle not found"));

        // 1. Generate Route
        List<double[]> route = generateInterpolatedRoute(
                pLat, pLng,
                dLat, dLng,
                ROUTE_STEPS
        );

        // 2. Initialize State
        SimulationState state = new SimulationState(deliveryRequestId, vehicle.getId(), route);
        activeSimulations.put(deliveryRequestId, state);

        // 3. Update Statuses
        request.setStatus(DeliveryRequestStatus.IN_TRANSIT);
        deliveryRequestRepository.save(request);

        vehicle.setStatus(VehicleStatus.IN_USE);
        // Set initial location to pickup
        vehicle.setCurrentLatitude(route.get(0)[0]);
        vehicle.setCurrentLongitude(route.get(0)[1]);
        vehicleRepository.save(vehicle);

        log.info("Started simulation for Delivery {} with Vehicle {}. Total steps: {}", deliveryRequestId, vehicle.getId(), ROUTE_STEPS);
    }

    public void stopSimulation(Long deliveryRequestId) {
        if (activeSimulations.remove(deliveryRequestId) != null) {
            log.info("Stopped simulation manually for Delivery {}", deliveryRequestId);
        }
    }

    /**
     * Polling task runs every 3 seconds to move vehicles to their next coordinate.
     */
    @Scheduled(fixedRate = 3000)
    @Transactional
    public void simulateMovementStep() {
        if (activeSimulations.isEmpty()) {
            return;
        }

        List<Long> completedSimulations = new ArrayList<>();

        for (SimulationState state : activeSimulations.values()) {
            state.incrementStep();

            // Fetch Vehicle and update location
            vehicleRepository.findById(state.getVehicleId()).ifPresent(vehicle -> {
                double[] currentCoord = state.getCurrentCoordinate();
                vehicle.setCurrentLatitude(currentCoord[0]);
                vehicle.setCurrentLongitude(currentCoord[1]);
                vehicleRepository.save(vehicle);
                log.info("Simulating Vehicle {}: moved to [{}, {}] (Step {}/{})", 
                        vehicle.getId(), currentCoord[0], currentCoord[1], state.getCurrentStep(), ROUTE_STEPS);
            });

            if (state.isCompleted()) {
                completedSimulations.add(state.getDeliveryRequestId());
                
                // Mark Delivery as DELIVERED
                deliveryRequestRepository.findById(state.getDeliveryRequestId()).ifPresent(request -> {
                    request.setStatus(DeliveryRequestStatus.DELIVERED);
                    deliveryRequestRepository.save(request);
                });

                // Mark Vehicle as AVAILABLE
                vehicleRepository.findById(state.getVehicleId()).ifPresent(vehicle -> {
                    vehicle.setStatus(VehicleStatus.AVAILABLE);
                    vehicleRepository.save(vehicle);
                });
                
                log.info("Simulation for Delivery {} completed. Vehicle {} arrived at destination.", 
                        state.getDeliveryRequestId(), state.getVehicleId());
            }
        }

        // Cleanup completed simulations
        completedSimulations.forEach(activeSimulations::remove);
    }

    /**
     * Polling task runs every 10 seconds to automatically start simulations
     * for assigned deliveries whose planned pickup time has arrived or passed.
     */
    @Scheduled(fixedRate = 10000)
    @Transactional
    public void autoStartSimulations() {
        LocalDateTime now = LocalDateTime.now();
        List<DeliveryRequest> readyToStart = deliveryRequestRepository.findByStatusAndPlannedPickupTimeLessThanEqual(
                DeliveryRequestStatus.ASSIGNED_TO_TRANSPORTER, now);
        
        for (DeliveryRequest request : readyToStart) {
            try {
                if (!activeSimulations.containsKey(request.getId())) {
                    startSimulation(request.getId());
                }
            } catch (Exception e) {
                log.error("Failed to auto-start simulation for request {}: {}", request.getId(), e.getMessage());
            }
        }
    }

    /**
     * Helper to generate a straight line path with evenly spaced points between pickup and delivery.
     * Can be replaced later by OSRM or Google Maps Directions API.
     */
    private List<double[]> generateInterpolatedRoute(double startLat, double startLng, double endLat, double endLng, int steps) {
        List<double[]> route = new ArrayList<>();
        double latStep = (endLat - startLat) / (steps - 1);
        double lngStep = (endLng - startLng) / (steps - 1);

        for (int i = 0; i < steps; i++) {
            double currentLat = startLat + (latStep * i);
            double currentLng = startLng + (lngStep * i);
            route.add(new double[]{currentLat, currentLng});
        }
        
        // Ensure last point is exactly the destination
        route.set(steps - 1, new double[]{endLat, endLng});
        return route;
    }
}
