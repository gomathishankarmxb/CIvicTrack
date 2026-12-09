package com.civictrack.domain;

public enum AssetCategory {
    ROAD("Roads"), STREETLIGHT("Streetlights"), WATER_TANK("Public water tanks"),
    DRAINAGE("Drainage"), PARK("Public parks"), BUS_STOP("Bus stops"),
    PUBLIC_TOILET("Public toilets"), GARBAGE_BIN("Garbage bins"), OTHER("Other");

    private final String label;

    AssetCategory(String label) { this.label = label; }
    public String getLabel() { return label; }
}
