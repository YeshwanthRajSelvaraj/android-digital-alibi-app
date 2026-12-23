package com.digitalalibi.chronologer.data.model;

public enum LocationMatchStatus {
    WITHIN_RADIUS("Within Configured Radius"),
    OUTSIDE_RADIUS("Outside Configured Radius"),
    LOCATION_UNAVAILABLE("GPS Coordinates Unavailable"),
    LOCATION_INVALID("Coordinates Invalid");

    public final String label;

    LocationMatchStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
