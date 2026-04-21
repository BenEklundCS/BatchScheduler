package org.batchscheduler.model;

public class Shipment {

    private int id;
    private String referenceCode;
    private String origin;
    private String destination;
    private String cargoType;
    private double weightKg;
    private long processingMs;
    private String status;

    public Shipment() {
    }

    public Shipment(int id, String referenceCode, String origin, String destination,
                    String cargoType, double weightKg, long processingMs, String status) {
        this.id = id;
        this.referenceCode = referenceCode;
        this.origin = origin;
        this.destination = destination;
        this.cargoType = cargoType;
        this.weightKg = weightKg;
        this.processingMs = processingMs;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getReferenceCode() { return referenceCode; }
    public void setReferenceCode(String referenceCode) { this.referenceCode = referenceCode; }

    public String getOrigin() { return origin; }
    public void setOrigin(String origin) { this.origin = origin; }

    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }

    public String getCargoType() { return cargoType; }
    public void setCargoType(String cargoType) { this.cargoType = cargoType; }

    public double getWeightKg() { return weightKg; }
    public void setWeightKg(double weightKg) { this.weightKg = weightKg; }

    public long getProcessingMs() { return processingMs; }
    public void setProcessingMs(long processingMs) { this.processingMs = processingMs; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return String.format("Shipment{%s, %s -> %s, %s, %.1fkg}",
                referenceCode, origin, destination, cargoType, weightKg);
    }
}
