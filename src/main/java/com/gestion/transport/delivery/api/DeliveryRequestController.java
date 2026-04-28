package com.gestion.transport.delivery.api;

import com.gestion.transport.delivery.api.dto.AssignTransporterRequest;
import com.gestion.transport.delivery.api.dto.AutoAssignDeliveryRequest;
import com.gestion.transport.delivery.api.dto.CompanyDecisionRequest;
import com.gestion.transport.delivery.api.dto.DeliveryRequestCreateRequest;
import com.gestion.transport.delivery.api.dto.DeliveryRequestResponse;
import com.gestion.transport.delivery.service.DeliveryAutoAssignmentService;
import com.gestion.transport.delivery.service.DeliveryRequestService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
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
@RequestMapping("/api/delivery-requests")
public class DeliveryRequestController {

    private final DeliveryRequestService deliveryRequestService;
    private final DeliveryAutoAssignmentService deliveryAutoAssignmentService;

    public DeliveryRequestController(
            DeliveryRequestService deliveryRequestService,
            DeliveryAutoAssignmentService deliveryAutoAssignmentService
    ) {
        this.deliveryRequestService = deliveryRequestService;
        this.deliveryAutoAssignmentService = deliveryAutoAssignmentService;
    }

    /** Donator creates a delivery request for a batch, targeting a delivery company. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DeliveryRequestResponse create(@Valid @RequestBody DeliveryRequestCreateRequest request) {
        return deliveryRequestService.create(request);
    }

    /** Delivery company lists requests addressed to it. */
    @GetMapping("/company/{companyDeliveryId}")
    public List<DeliveryRequestResponse> listForCompany(@PathVariable Long companyDeliveryId) {
        return deliveryRequestService.listForCompany(companyDeliveryId);
    }

    /** Transporter dashboard lists deliveries assigned to transporter. */
    @GetMapping("/transporter/{transporterId}")
    public List<DeliveryRequestResponse> listForTransporter(@PathVariable Long transporterId) {
        return deliveryRequestService.listForTransporter(transporterId);
    }

    @PostMapping("/{deliveryRequestId}/company/accept")
    public DeliveryRequestResponse accept(
            @PathVariable Long deliveryRequestId,
            @RequestParam Long companyDeliveryId
    ) {
        return deliveryRequestService.accept(deliveryRequestId, companyDeliveryId);
    }

    @PostMapping("/{deliveryRequestId}/company/decline")
    public DeliveryRequestResponse decline(
            @PathVariable Long deliveryRequestId,
            @RequestParam Long companyDeliveryId,
            @RequestBody(required = false) CompanyDecisionRequest request
    ) {
        return deliveryRequestService.decline(deliveryRequestId, companyDeliveryId, request);
    }

    @PostMapping("/{deliveryRequestId}/company/assign-transporter")
    public DeliveryRequestResponse assignTransporter(
            @PathVariable Long deliveryRequestId,
            @RequestParam Long companyDeliveryId,
            @Valid @RequestBody AssignTransporterRequest request
    ) {
        return deliveryRequestService.assignTransporter(deliveryRequestId, companyDeliveryId, request);
    }

    /** Company: pick best transporter + vehicle from availability, capacity, distance, and workload. */
    @PostMapping("/{deliveryRequestId}/company/auto-assign")
    public DeliveryRequestResponse autoAssign(
            @PathVariable Long deliveryRequestId,
            @RequestParam Long companyDeliveryId,
            @Valid @RequestBody AutoAssignDeliveryRequest request
    ) {
        return deliveryAutoAssignmentService.autoAssign(deliveryRequestId, companyDeliveryId, request);
    }
}
