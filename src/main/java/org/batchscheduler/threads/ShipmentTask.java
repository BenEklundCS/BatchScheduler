package org.batchscheduler.threads;

import org.batchscheduler.model.Shipment;
import org.batchscheduler.model.ShipmentResult;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.concurrent.Callable;

import static java.lang.Thread.sleep;

public class ShipmentTask implements Callable<ShipmentResult> {
    private static final Logger log = LoggerFactory.getLogger(ShipmentTask.class);
    private static final double BASE_DAYS_PER_1000KG = 1.0;
    private static final Map<String, Double> CARRIER_SPEED = Map.of(
            "SwiftHaul",   0.5,   // 2x faster than base
            "FreightCo",   1.0,   // baseline
            "BulkTransit", 0.8,   // slightly faster, built for volume
            "RailEx",      0.6,   // efficient for heavy loads
            "HazRoute",    2.0    // 2x slower, regulatory overhead
    );

    private final Shipment shipment;

    public ShipmentTask(Shipment shipment) {
        this.shipment = shipment;
    }

    @Override
    public ShipmentResult call() throws Exception {
        int id = shipment.getId();
        String referenceCode = shipment.getReferenceCode();
        double weightKg = shipment.getWeightKg();
        String cargoType = shipment.getCargoType();

        String carrier = getCarrier(cargoType, weightKg);
        int deliveryDays = getDeliveryDays(carrier, weightKg);

        log.info("{} {} -> {}  [{}ms, {}]",
                referenceCode, shipment.getOrigin(), shipment.getDestination(),
                shipment.getProcessingMs(), carrier);

        long startTime = System.nanoTime();
        try {
            sleep(shipment.getProcessingMs());
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        long actualProcessingMs = (System.nanoTime() - startTime) / 1_000_000;

        log.info("{} done in {}ms -> {}", referenceCode, actualProcessingMs, carrier);

        String destination = shipment.getDestination();
        String origin = shipment.getOrigin();

        String notes = "Shipment ID: " + String.valueOf(id)
                + "Reference code: " + referenceCode
                + "Carrier: " + carrier
                + "Origin: " + origin
                + "Destination: " + destination
                + "Cargo: " + cargoType
                + "Weight (kg): " + weightKg
                + "Estimated delivery days: " + deliveryDays;


        ShipmentResult result = new ShipmentResult(
                id,
                referenceCode,
                carrier,
                deliveryDays,
                actualProcessingMs,
                true,
                notes
        );
        return result;
    }


    // Carriers:
    // "FreightCo", "RailEx", "SwiftHaul", "BulkTransit", "HazRoute"
    // Cargo types:
    // "General", "Perishable", "Hazmat", "Oversized"
    // Weights:
    /*
     - General: 1,500 - 8,000 kg
     - Perishable: 500 - 3,500 kg
     - Hazmat: 4,000 - 15,000 kg
     - Oversized: 10,000 - 30,000 kg
     */

    // carrier assignment regulatory business logic:
    private String getCarrier(String cargoType, double weightKg) {
        switch (cargoType) {
            case "Hazmat":
                return "HazRoute";
            case "General":
                if (weightKg > 5_000) {
                    return "RailEx";
                }
                return "FreightCo";
            case "Perishable":
                if (weightKg > 3_000) {
                    return "BulkTransit";
                }
                return "SwiftHaul";
            case "Oversized":
                if (weightKg < 12_000) {
                    return "BulkTransit";
                }
                return "RailEx";
        }
        return "FreightCo";
    }

    // estimations scaled to 1-14 days
    private int getDeliveryDays(String carrier, double weightKg) {
        int days = (int) Math.ceil((weightKg / 1000.0) * BASE_DAYS_PER_1000KG * CARRIER_SPEED.get(carrier));
        return Math.max(1, Math.min(days, 14));
    }
}
