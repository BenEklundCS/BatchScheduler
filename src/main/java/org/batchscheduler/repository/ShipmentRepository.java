package org.batchscheduler.repository;

import org.batchscheduler.model.Shipment;
import org.batchscheduler.model.ShipmentResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ShipmentRepository {

    private static final Logger log = LoggerFactory.getLogger(ShipmentRepository.class);
    private final DataSource dataSource;

    public ShipmentRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public List<Shipment> fetchPending() {
        List<Shipment> shipments = new ArrayList<>();
        String sql = "SELECT id, reference_code, origin, destination, cargo_type, "
                + "weight_kg, processing_ms, status FROM shipments WHERE status = 'PENDING'";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                shipments.add(mapShipment(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch pending shipments", e);
        }

        log.debug("Fetched {} pending shipments", shipments.size());
        return shipments;
    }

    public void markDispatched(int shipmentId, String carrier, int deliveryDays) {
        String updateSql = "UPDATE shipments SET status = 'DISPATCHED' WHERE id = ?";
        String refSql = "SELECT reference_code FROM shipments WHERE id = ?";
        String insertSql = "INSERT INTO shipment_results "
                + "(shipment_id, reference_code, carrier_assigned, estimated_delivery_days, "
                + "actual_processing_ms, success, notes) VALUES (?, ?, ?, ?, 0, 1, 'Dispatched successfully')";

        try (Connection conn = dataSource.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String refCode;
                try (PreparedStatement refPs = conn.prepareStatement(refSql)) {
                    refPs.setInt(1, shipmentId);
                    try (ResultSet rs = refPs.executeQuery()) {
                        rs.next();
                        refCode = rs.getString("reference_code");
                    }
                }

                try (PreparedStatement updatePs = conn.prepareStatement(updateSql)) {
                    updatePs.setInt(1, shipmentId);
                    updatePs.executeUpdate();
                }

                try (PreparedStatement insertPs = conn.prepareStatement(insertSql)) {
                    insertPs.setInt(1, shipmentId);
                    insertPs.setString(2, refCode);
                    insertPs.setString(3, carrier);
                    insertPs.setInt(4, deliveryDays);
                    insertPs.executeUpdate();
                }

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to mark shipment dispatched: " + shipmentId, e);
        }

        log.debug("Marked shipment {} as DISPATCHED via {}", shipmentId, carrier);
    }

    public void markFailed(int shipmentId, String reason) {
        String updateSql = "UPDATE shipments SET status = 'FAILED' WHERE id = ?";
        String refSql = "SELECT reference_code FROM shipments WHERE id = ?";
        String insertSql = "INSERT INTO shipment_results "
                + "(shipment_id, reference_code, carrier_assigned, estimated_delivery_days, "
                + "actual_processing_ms, success, notes) VALUES (?, ?, '', 0, 0, 0, ?)";

        try (Connection conn = dataSource.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String refCode;
                try (PreparedStatement refPs = conn.prepareStatement(refSql)) {
                    refPs.setInt(1, shipmentId);
                    try (ResultSet rs = refPs.executeQuery()) {
                        rs.next();
                        refCode = rs.getString("reference_code");
                    }
                }

                try (PreparedStatement updatePs = conn.prepareStatement(updateSql)) {
                    updatePs.setInt(1, shipmentId);
                    updatePs.executeUpdate();
                }

                try (PreparedStatement insertPs = conn.prepareStatement(insertSql)) {
                    insertPs.setInt(1, shipmentId);
                    insertPs.setString(2, refCode);
                    insertPs.setString(3, reason);
                    insertPs.executeUpdate();
                }

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to mark shipment failed: " + shipmentId, e);
        }

        log.debug("Marked shipment {} as FAILED: {}", shipmentId, reason);
    }

    public List<ShipmentResult> fetchResults() {
        List<ShipmentResult> results = new ArrayList<>();
        String sql = "SELECT shipment_id, reference_code, carrier_assigned, "
                + "estimated_delivery_days, actual_processing_ms, success, notes "
                + "FROM shipment_results";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                results.add(mapResult(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch shipment results", e);
        }

        log.debug("Fetched {} shipment results", results.size());
        return results;
    }

    private Shipment mapShipment(ResultSet rs) throws SQLException {
        return new Shipment(
                rs.getInt("id"),
                rs.getString("reference_code"),
                rs.getString("origin"),
                rs.getString("destination"),
                rs.getString("cargo_type"),
                rs.getDouble("weight_kg"),
                rs.getLong("processing_ms"),
                rs.getString("status")
        );
    }

    private ShipmentResult mapResult(ResultSet rs) throws SQLException {
        return new ShipmentResult(
                rs.getInt("shipment_id"),
                rs.getString("reference_code"),
                rs.getString("carrier_assigned"),
                rs.getInt("estimated_delivery_days"),
                rs.getLong("actual_processing_ms"),
                rs.getInt("success") == 1,
                rs.getString("notes")
        );
    }
}
