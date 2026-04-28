package com.gestion.transport.delivery.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "delivery_requests")
public class DeliveryRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** References the donor's batch (Batch entity lives elsewhere; use static id for now). */
    @Column(name = "batch_id", nullable = false)
    private Long batchId;

    /** Delivery company that should see and respond to this request. */
    @Column(name = "company_delivery_id", nullable = false)
    private Long companyDeliveryId;

    @Column(nullable = false)
    private Long donorId;

    @Column(nullable = false)
    private Long receiverId;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal weightKg;

    @Column(length = 255, nullable = false)
    private String pickupAddress;

    @Column(length = 255, nullable = false)
    private String deliveryAddress;

    @Column(name = "pickup_latitude")
    private Double pickupLatitude;

    @Column(name = "pickup_longitude")
    private Double pickupLongitude;

    @Column(name = "delivery_latitude")
    private Double deliveryLatitude;

    @Column(name = "delivery_longitude")
    private Double deliveryLongitude;

    /** Donor: earliest acceptable pickup instant (window start). */
    @Column(name = "requested_pickup_start", nullable = false)
    private LocalDateTime requestedPickupStart;

    /** Donor: latest acceptable pickup instant (window end). */
    @Column(name = "requested_pickup_end", nullable = false)
    private LocalDateTime requestedPickupEnd;

    /** Donor: optional start of acceptable delivery window. */
    @Column(name = "requested_delivery_start")
    private LocalDateTime requestedDeliveryStart;

    /** Donor: latest acceptable delivery instant. */
    @Column(name = "requested_delivery_end", nullable = false)
    private LocalDateTime requestedDeliveryEnd;

    @Enumerated(EnumType.STRING)
    @Column(name = "urgency", nullable = false, length = 20)
    private UrgencyLevel urgency;

    /** Company: concrete pickup time once a transporter is scheduled. */
    @Column(name = "planned_pickup_time")
    private LocalDateTime plannedPickupTime;

    /** Company: concrete delivery time once a transporter is scheduled. */
    @Column(name = "planned_delivery_time")
    private LocalDateTime plannedDeliveryTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private DeliveryRequestStatus status;

    @Column(length = 500)
    private String companyDecisionReason;

    private LocalDateTime companyDecisionAt;

    @Column(name = "assigned_transporter_id")
    private Long assignedTransporterId;

    @Column(name = "assigned_vehicle_id")
    private Long assignedVehicleId;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    public void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
        if (this.status == null) {
            this.status = DeliveryRequestStatus.PENDING_COMPANY_DECISION;
        }
        if (this.urgency == null) {
            this.urgency = UrgencyLevel.NORMAL;
        }
    }

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getBatchId() {
        return batchId;
    }

    public void setBatchId(Long batchId) {
        this.batchId = batchId;
    }

    public Long getCompanyDeliveryId() {
        return companyDeliveryId;
    }

    public void setCompanyDeliveryId(Long companyDeliveryId) {
        this.companyDeliveryId = companyDeliveryId;
    }

    public Long getDonorId() {
        return donorId;
    }

    public void setDonorId(Long donorId) {
        this.donorId = donorId;
    }

    public Long getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(Long receiverId) {
        this.receiverId = receiverId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getWeightKg() {
        return weightKg;
    }

    public void setWeightKg(BigDecimal weightKg) {
        this.weightKg = weightKg;
    }

    public String getPickupAddress() {
        return pickupAddress;
    }

    public void setPickupAddress(String pickupAddress) {
        this.pickupAddress = pickupAddress;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }

    public LocalDateTime getRequestedPickupStart() {
        return requestedPickupStart;
    }

    public void setRequestedPickupStart(LocalDateTime requestedPickupStart) {
        this.requestedPickupStart = requestedPickupStart;
    }

    public LocalDateTime getRequestedPickupEnd() {
        return requestedPickupEnd;
    }

    public void setRequestedPickupEnd(LocalDateTime requestedPickupEnd) {
        this.requestedPickupEnd = requestedPickupEnd;
    }

    public LocalDateTime getRequestedDeliveryStart() {
        return requestedDeliveryStart;
    }

    public void setRequestedDeliveryStart(LocalDateTime requestedDeliveryStart) {
        this.requestedDeliveryStart = requestedDeliveryStart;
    }

    public LocalDateTime getRequestedDeliveryEnd() {
        return requestedDeliveryEnd;
    }

    public void setRequestedDeliveryEnd(LocalDateTime requestedDeliveryEnd) {
        this.requestedDeliveryEnd = requestedDeliveryEnd;
    }

    public UrgencyLevel getUrgency() {
        return urgency;
    }

    public void setUrgency(UrgencyLevel urgency) {
        this.urgency = urgency;
    }

    public LocalDateTime getPlannedPickupTime() {
        return plannedPickupTime;
    }

    public void setPlannedPickupTime(LocalDateTime plannedPickupTime) {
        this.plannedPickupTime = plannedPickupTime;
    }

    public LocalDateTime getPlannedDeliveryTime() {
        return plannedDeliveryTime;
    }

    public void setPlannedDeliveryTime(LocalDateTime plannedDeliveryTime) {
        this.plannedDeliveryTime = plannedDeliveryTime;
    }

    public DeliveryRequestStatus getStatus() {
        return status;
    }

    public void setStatus(DeliveryRequestStatus status) {
        this.status = status;
    }

    public String getCompanyDecisionReason() {
        return companyDecisionReason;
    }

    public void setCompanyDecisionReason(String companyDecisionReason) {
        this.companyDecisionReason = companyDecisionReason;
    }

    public LocalDateTime getCompanyDecisionAt() {
        return companyDecisionAt;
    }

    public void setCompanyDecisionAt(LocalDateTime companyDecisionAt) {
        this.companyDecisionAt = companyDecisionAt;
    }

    public Long getAssignedTransporterId() {
        return assignedTransporterId;
    }

    public void setAssignedTransporterId(Long assignedTransporterId) {
        this.assignedTransporterId = assignedTransporterId;
    }

    public Long getAssignedVehicleId() {
        return assignedVehicleId;
    }

    public void setAssignedVehicleId(Long assignedVehicleId) {
        this.assignedVehicleId = assignedVehicleId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public Double getPickupLatitude() {
        return pickupLatitude;
    }

    public void setPickupLatitude(Double pickupLatitude) {
        this.pickupLatitude = pickupLatitude;
    }

    public Double getPickupLongitude() {
        return pickupLongitude;
    }

    public void setPickupLongitude(Double pickupLongitude) {
        this.pickupLongitude = pickupLongitude;
    }

    public Double getDeliveryLatitude() {
        return deliveryLatitude;
    }

    public void setDeliveryLatitude(Double deliveryLatitude) {
        this.deliveryLatitude = deliveryLatitude;
    }

    public Double getDeliveryLongitude() {
        return deliveryLongitude;
    }

    public void setDeliveryLongitude(Double deliveryLongitude) {
        this.deliveryLongitude = deliveryLongitude;
    }
}
