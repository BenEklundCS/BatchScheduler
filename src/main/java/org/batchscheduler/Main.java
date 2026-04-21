package org.batchscheduler;

import org.batchscheduler.config.DatabaseConfig;
import org.batchscheduler.model.Shipment;
import org.batchscheduler.model.ShipmentReport;
import org.batchscheduler.repository.ShipmentRepository;
import org.batchscheduler.threads.BatchScheduler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        process();
    }

    private static void process() {
        DatabaseConfig dbConfig = new DatabaseConfig();
        ShipmentRepository repository = new ShipmentRepository(dbConfig.getDataSource());

        List<Shipment> pending = repository.fetchPending();
        log.info("Loaded {} pending shipments", pending.size());

        long totalProcessingMs = pending.stream().mapToLong(Shipment::getProcessingMs).sum();
        long generalCount = pending.stream().filter(s -> s.getCargoType().equals("General")).count();
        long perishableCount = pending.stream().filter(s -> s.getCargoType().equals("Perishable")).count();
        long hazmatCount = pending.stream().filter(s -> s.getCargoType().equals("Hazmat")).count();
        long oversizedCount = pending.stream().filter(s -> s.getCargoType().equals("Oversized")).count();

        System.out.println();
        System.out.println("=== Shipment Batch Summary ===");
        System.out.printf("  Total shipments:  %d%n", pending.size());
        System.out.printf("  Cargo breakdown:  General=%d  Perishable=%d  Hazmat=%d  Oversized=%d%n",
                generalCount, perishableCount, hazmatCount, oversizedCount);
        System.out.printf("  Sequential time:  %,.1f seconds%n", totalProcessingMs / 1000.0);
        System.out.println();
        System.out.println("  First 10:");
        pending.stream().limit(10).forEach(s ->
                System.out.printf("    %-10s  %-22s -> %-22s  %-12s  %,.1f kg  [%dms]%n",
                        s.getReferenceCode(), s.getOrigin(), s.getDestination(),
                        s.getCargoType(), s.getWeightKg(), s.getProcessingMs()));
        System.out.println("    ...");
        System.out.println();

        System.out.println("Ready for batch processing.");

        BatchScheduler scheduler = new BatchScheduler(repository, pending);
        ShipmentReport report = scheduler.process();
        System.out.println(report);
    }
}
