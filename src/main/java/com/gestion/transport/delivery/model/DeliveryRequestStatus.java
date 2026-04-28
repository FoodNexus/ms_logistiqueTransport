package com.gestion.transport.delivery.model;

public enum DeliveryRequestStatus {
    PENDING_COMPANY_DECISION,
    ACCEPTED_BY_COMPANY,
    DECLINED_BY_COMPANY,
    ASSIGNED_TO_TRANSPORTER,
    PICKED_UP,
    IN_TRANSIT,
    ARRIVED_AT_RECEIVER,
    DELIVERED,
    CANCELLED
}
