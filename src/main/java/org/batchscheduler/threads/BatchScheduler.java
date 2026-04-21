package org.batchscheduler.threads;

import org.batchscheduler.model.Shipment;
import org.batchscheduler.model.ShipmentReport;
import org.batchscheduler.model.ShipmentResult;
import org.batchscheduler.repository.ShipmentRepository;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class BatchScheduler {
    private final ExecutorService executorService = Executors.newFixedThreadPool(16);

    private final ShipmentRepository shipmentRepository;
    private final List<Shipment> pendingShipments;

    public BatchScheduler(ShipmentRepository shipmentRepository, List<Shipment> pendingShipments) {
        this.shipmentRepository = shipmentRepository;
        this.pendingShipments = pendingShipments;
    }

    public ShipmentReport process() {
        try {
            System.out.println("BatchScheduler | process()");
            List<ShipmentTask> tasks = getTasks();
            System.out.println("BatchScheduler | processing " + tasks.size() + " tasks...");
            long startTime = System.nanoTime();
            List<Future<ShipmentResult>> futures = invokeAllTasks(tasks);
            List<ShipmentResult> results = resolveTaskFutures(futures);
            long wallTimeMs = (System.nanoTime() - startTime) / 1_000_000;
            return buildShipmentReport(results, wallTimeMs);
        } finally {
            executorService.close();
        }
    }

    private List<ShipmentTask> getTasks() {
        List<ShipmentTask> tasks = new ArrayList<>();
        for (Shipment shipment : pendingShipments) {
            ShipmentTask task = new ShipmentTask(shipment);
            tasks.add(task);
        }
        return tasks;
    }

    private List<Future<ShipmentResult>> invokeAllTasks(List<ShipmentTask> tasks) {
        try {
            return executorService.invokeAll(tasks);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    private List<ShipmentResult> resolveTaskFutures(List<Future<ShipmentResult>> futures) {
        try {
            List<ShipmentResult> results = new ArrayList<>();
            for (Future<ShipmentResult> future : futures) {
                ShipmentResult result = future.get();
                shipmentRepository.markDispatched(result.getShipmentId(), result.getCarrierAssigned(), result.getEstimatedDeliveryDays());
                results.add(result);
            }
            return results;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private ShipmentReport buildShipmentReport(List<ShipmentResult> results, long wallTimeMs) {
        int shipmentCount = results.size();
        long totalProcessingMs = results.stream()
                .mapToLong(ShipmentResult::getActualProcessingMs)
                .sum();
        long avgMs = shipmentCount > 0 ? totalProcessingMs / shipmentCount : 0;
        return new ShipmentReport(
                shipmentCount,
                shipmentCount,
                Duration.ofMillis(wallTimeMs),
                Duration.ofMillis(avgMs)
        );
    }
}
