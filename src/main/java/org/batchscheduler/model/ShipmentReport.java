package org.batchscheduler.model;

import java.time.Duration;

public record ShipmentReport(
        int shipmentCount,
        int dispatched,
        Duration wallTime,
        Duration averageProcessTime
) {

    @Override
    public String toString() {
        return String.format(
                "=== Dispatch Report ===%n"
              + "  Dispatched:   %d / %d%n"
              + "  Wall time:    %.1fs%n"
              + "  Avg process:  %,dms",
                dispatched, shipmentCount,
                wallTime.toMillis() / 1000.0,
                averageProcessTime.toMillis()
        );
    }
}
