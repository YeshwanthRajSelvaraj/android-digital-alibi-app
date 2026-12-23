package com.digitalalibi.chronologer.data.model;

public enum TimeMatchStatus {
    WITHIN_WINDOW("Within Incident Window"),
    OUTSIDE_WINDOW("Outside Incident Window"),
    TIMESTAMP_UNAVAILABLE("Capture Time Unavailable");

    public final String label;

    TimeMatchStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
