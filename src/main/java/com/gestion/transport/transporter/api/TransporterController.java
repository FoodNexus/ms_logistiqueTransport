package com.gestion.transport.transporter.api;

import com.gestion.transport.transporter.api.dto.TransporterRequest;
import com.gestion.transport.transporter.api.dto.TransporterResponse;
import com.gestion.transport.transporter.service.TransporterService;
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
import org.springframework.web.bind.annotation.RequestParam;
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
@RequestMapping("/api/transporters")

public class TransporterController {

    private final TransporterService transporterService;

    public TransporterController(TransporterService transporterService) {
        this.transporterService = transporterService;
    }

    /** Company id is in the JSON body (no users table required yet). */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransporterResponse create(@Valid @RequestBody TransporterRequest request) {
        return transporterService.create(request);
    }

    @GetMapping
    public List<TransporterResponse> list(@RequestParam Long companyDeliveryId) {
        return transporterService.list(companyDeliveryId);
    }

    @GetMapping("/{transporterId}")
    public TransporterResponse get(
            @PathVariable Long transporterId,
            @RequestParam Long companyDeliveryId
    ) {
        return transporterService.get(companyDeliveryId, transporterId);
    }

    @PutMapping("/{transporterId}")
    public TransporterResponse update(
            @PathVariable Long transporterId,
            @Valid @RequestBody TransporterRequest request
    ) {
        return transporterService.update(transporterId, request);
    }

    @DeleteMapping("/{transporterId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @PathVariable Long transporterId,
            @RequestParam Long companyDeliveryId
    ) {
        transporterService.delete(companyDeliveryId, transporterId);
    }
}
