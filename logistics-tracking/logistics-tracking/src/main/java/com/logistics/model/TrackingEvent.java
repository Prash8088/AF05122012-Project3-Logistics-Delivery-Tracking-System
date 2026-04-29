package com.logistics.model;

import java.time.LocalDateTime;

public class TrackingEvent {
    private int id;
    private int shipmentId;
    private Shipment.Status status;
    private String location;
    private String note;
    private LocalDateTime createdAt;

    public TrackingEvent() { }

    public TrackingEvent(int id, int shipmentId, Shipment.Status status,
                         String location, String note, LocalDateTime createdAt) {
        this.id = id;
        this.shipmentId = shipmentId;
        this.status = status;
        this.location = location;
        this.note = note;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getShipmentId() { return shipmentId; }
    public void setShipmentId(int shipmentId) { this.shipmentId = shipmentId; }

    public Shipment.Status getStatus() { return status; }
    public void setStatus(Shipment.Status status) { this.status = status; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
