package com.gestion.transport.transporter.api.dto;

import com.gestion.transport.transporter.model.TransporterAvailabilityStatus;
import java.time.LocalDateTime;

public class TransporterResponse {

    private Long id;
    private Long companyDeliveryId;
    private String fullName;
    private String phone;
    private String email;
    private String notes;
    private boolean active;
    private TransporterAvailabilityStatus availabilityStatus;
    private boolean busyNow;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCompanyDeliveryId() {
        return companyDeliveryId;
    }

    public void setCompanyDeliveryId(Long companyDeliveryId) {
        this.companyDeliveryId = companyDeliveryId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public TransporterAvailabilityStatus getAvailabilityStatus() {
        return availabilityStatus;
    }

    public void setAvailabilityStatus(TransporterAvailabilityStatus availabilityStatus) {
        this.availabilityStatus = availabilityStatus;
    }

    public boolean isBusyNow() {
        return busyNow;
    }

    public void setBusyNow(boolean busyNow) {
        this.busyNow = busyNow;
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
}
