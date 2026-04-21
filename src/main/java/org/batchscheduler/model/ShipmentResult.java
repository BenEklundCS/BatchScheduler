package org.batchscheduler.model;

public class ShipmentResult {

    private int shipmentId;
    private String referenceCode;
    private String carrierAssigned;
    private int estimatedDeliveryDays;
    private long actualProcessingMs;
    private boolean success;
    private String notes;

    public ShipmentResult(int shipmentId, String referenceCode, String carrierAssigned,
                          int estimatedDeliveryDays, long actualProcessingMs,
                          boolean success, String notes) {
        this.shipmentId = shipmentId;
        this.referenceCode = referenceCode;
        this.carrierAssigned = carrierAssigned;
        this.estimatedDeliveryDays = estimatedDeliveryDays;
        this.actualProcessingMs = actualProcessingMs;
        this.success = success;
        this.notes = notes;
    }

    public int getShipmentId() { return shipmentId; }
    public void setShipmentId(int shipmentId) { this.shipmentId = shipmentId; }

    public String getReferenceCode() { return referenceCode; }
    public void setReferenceCode(String referenceCode) { this.referenceCode = referenceCode; }

    public String getCarrierAssigned() { return carrierAssigned; }
    public void setCarrierAssigned(String carrierAssigned) { this.carrierAssigned = carrierAssigned; }

    public int getEstimatedDeliveryDays() { return estimatedDeliveryDays; }
    public void setEstimatedDeliveryDays(int estimatedDeliveryDays) { this.estimatedDeliveryDays = estimatedDeliveryDays; }

    public long getActualProcessingMs() { return actualProcessingMs; }
    public void setActualProcessingMs(long actualProcessingMs) { this.actualProcessingMs = actualProcessingMs; }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    @Override
    public String toString() {
        return String.format("ShipmentResult{shipmentId=%d, %s, carrier=%s, days=%d, %s}",
                shipmentId, referenceCode, carrierAssigned, estimatedDeliveryDays,
                success ? "SUCCESS" : "FAILED");
    }
}
