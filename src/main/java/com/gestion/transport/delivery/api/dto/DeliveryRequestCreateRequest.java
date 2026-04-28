package com.gestion.transport.delivery.api.dto;

import com.gestion.transport.delivery.model.UrgencyLevel;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Body for donator creating a delivery request for a batch, targeting a delivery company.
 * Donor supplies time windows and urgency; the company sets planned times when scheduling.
 */
public class DeliveryRequestCreateRequest {

    @NotNull
    private Long batchId;

    @NotNull
    private Long companyDeliveryId;

    @NotNull
    private Long donorId;

    @NotNull
    private Long receiverId;

    @NotBlank
    private String title;

    private String description;

    @NotNull
    @DecimalMin("0.01")
    private BigDecimal weightKg;

    @NotBlank
    private String pickupAddress;

    @NotBlank
    private String deliveryAddress;

    private Double pickupLatitude;
    private Double pickupLongitude;
    private Double deliveryLatitude;
    private Double deliveryLongitude;

    @NotNull
    private LocalDateTime requestedPickupStart;

    @NotNull
    private LocalDateTime requestedPickupEnd;

    private LocalDateTime requestedDeliveryStart;

    @NotNull
    private LocalDateTime requestedDeliveryEnd;

    @NotNull
    private UrgencyLevel urgency;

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
