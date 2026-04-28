package com.gestion.transport.delivery.api;

import com.gestion.transport.delivery.service.VehicleTrackingSimulationService;
import com.gestion.transport.vehicle.model.Vehicle;
import com.gestion.transport.vehicle.repository.VehicleRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@CrossOrigin(origins = "http://localhost:4200")
@RequestMapping("/api/simulation")
public class SimulationController {

    private final VehicleTrackingSimulationService simulationService;
    private final VehicleRepository vehicleRepository;

    public SimulationController(VehicleTrackingSimulationService simulationService, VehicleRepository vehicleRepository) {
        this.simulationService = simulationService;
        this.vehicleRepository = vehicleRepository;
    }

    @PostMapping("/start/{deliveryRequestId}")
    public ResponseEntity<Map<String, String>> startSimulation(@PathVariable Long deliveryRequestId) {
        simulationService.startSimulation(deliveryRequestId);
        return ResponseEntity.ok(Map.of("message", "Simulation started successfully for delivery " + deliveryRequestId));
    }

    @PostMapping("/stop/{deliveryRequestId}")
    public ResponseEntity<Map<String, String>> stopSimulation(@PathVariable Long deliveryRequestId) {
        simulationService.stopSimulation(deliveryRequestId);
        return ResponseEntity.ok(Map.of("message", "Simulation stopped successfully for delivery " + deliveryRequestId));
    }
    
    @GetMapping("/vehicles/{vehicleId}/location")
    public ResponseEntity<Map<String, Double>> getVehicleLocation(@PathVariable Long vehicleId) {
        return vehicleRepository.findById(vehicleId)
                .map(vehicle -> {
                    Double lat = vehicle.getCurrentLatitude();
                    Double lng = vehicle.getCurrentLongitude();
                    if (lat == null || lng == null) {
                        return ResponseEntity.notFound().<Map<String, Double>>build();
                    }
                    return ResponseEntity.ok(Map.of("latitude", lat, "longitude", lng));
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
