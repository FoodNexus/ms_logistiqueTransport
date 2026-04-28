package com.gestion.transport.transporter.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import com.gestion.transport.transporter.model.TransporterAvailabilityStatus;

public class TransporterRequest {

    /** Delivery company that owns this transporter (until auth / user service provides it). */
    @NotNull
    private Long companyDeliveryId;

    @NotBlank
    private String fullName;

    private String phone;

    private String email;

    private String notes;

    @NotNull
    private Boolean active;

    private TransporterAvailabilityStatus availabilityStatus;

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

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public TransporterAvailabilityStatus getAvailabilityStatus() {
        return availabilityStatus;
    }

    public void setAvailabilityStatus(TransporterAvailabilityStatus availabilityStatus) {
        this.availabilityStatus = availabilityStatus;
    }
}
