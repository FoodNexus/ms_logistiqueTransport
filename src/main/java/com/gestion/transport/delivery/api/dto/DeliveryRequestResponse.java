package com.gestion.transport.delivery.api.dto;

import com.gestion.transport.delivery.model.DeliveryRequestStatus;
import com.gestion.transport.delivery.model.UrgencyLevel;
import com.gestion.transport.delivery.service.DeliveryTimePhase;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class DeliveryRequestResponse {

    private Long id;
    private Long batchId;
    private Long companyDeliveryId;
    private Long donorId;
    private Long receiverId;
    private String title;
    private String description;
    private BigDecimal weightKg;
    private String pickupAddress;
    private String deliveryAddress;
    private Double pickupLatitude;
    private Double pickupLongitude;
    private Double deliveryLatitude;
    private Double deliveryLongitude;
    private LocalDateTime requestedPickupStart;
    private LocalDateTime requestedPickupEnd;
    private LocalDateTime requestedDeliveryStart;
    private LocalDateTime requestedDeliveryEnd;
    private UrgencyLevel urgency;
    private LocalDateTime plannedPickupTime;
    private LocalDateTime plannedDeliveryTime;
    private DeliveryRequestStatus status;
    private String companyDecisionReason;
    private LocalDateTime companyDecisionAt;
    private Long assignedTransporterId;
    private Long assignedVehicleId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private DeliveryTimePhase timePhase;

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

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public DeliveryTimePhase getTimePhase() {
        return timePhase;
    }

    public void setTimePhase(DeliveryTimePhase timePhase) {
        this.timePhase = timePhase;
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
