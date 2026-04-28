package com.gestion.transport.vehicle.api;

import com.gestion.transport.vehicle.api.dto.VehicleRequest;
import com.gestion.transport.vehicle.api.dto.VehicleResponse;
import com.gestion.transport.vehicle.service.VehicleService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin(
        origins = "http://localhost:4200",
        methods = {
                org.springframework.web.bind.annotation.RequestMethod.GET,
                org.springframework.web.bind.annotation.RequestMethod.POST,
                org.springframework.web.bind.annotation.RequestMethod.PUT,
                org.springframework.web.bind.annotation.RequestMethod.DELETE,
                org.springframework.web.bind.annotation.RequestMethod.OPTIONS
        }
)
@RequestMapping("/api/companies/{companyDeliveryId}/vehicles")
public class VehicleController {

    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VehicleResponse create(
            @PathVariable Long companyDeliveryId,
            @Valid @RequestBody VehicleRequest request
    ) {
        return vehicleService.create(companyDeliveryId, request);
    }

    @GetMapping
    public List<VehicleResponse> list(@PathVariable Long companyDeliveryId) {
        return vehicleService.list(companyDeliveryId);
    }

    @GetMapping("/{vehicleId}")
    public VehicleResponse get(
            @PathVariable Long companyDeliveryId,
            @PathVariable Long vehicleId
    ) {
        return vehicleService.get(companyDeliveryId, vehicleId);
    }

    @PutMapping("/{vehicleId}")
    public VehicleResponse update(
            @PathVariable Long companyDeliveryId,
            @PathVariable Long vehicleId,
            @Valid @RequestBody VehicleRequest request
    ) {
        return vehicleService.update(companyDeliveryId, vehicleId, request);
    }

    @DeleteMapping("/{vehicleId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @PathVariable Long companyDeliveryId,
            @PathVariable Long vehicleId
    ) {
        vehicleService.delete(companyDeliveryId, vehicleId);
    }
}
