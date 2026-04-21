DROP TABLE IF EXISTS shipment_results;
DROP TABLE IF EXISTS shipments;

CREATE TABLE shipments (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    reference_code TEXT NOT NULL,
    origin TEXT NOT NULL,
    destination TEXT NOT NULL,
    cargo_type TEXT NOT NULL,
    weight_kg REAL NOT NULL,
    processing_ms INTEGER NOT NULL,
    status TEXT NOT NULL DEFAULT 'PENDING'
);

CREATE TABLE shipment_results (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    shipment_id INTEGER NOT NULL,
    reference_code TEXT NOT NULL,
    carrier_assigned TEXT NOT NULL,
    estimated_delivery_days INTEGER NOT NULL,
    actual_processing_ms INTEGER NOT NULL,
    success INTEGER NOT NULL,
    notes TEXT,
    FOREIGN KEY (shipment_id) REFERENCES shipments(id)
);
