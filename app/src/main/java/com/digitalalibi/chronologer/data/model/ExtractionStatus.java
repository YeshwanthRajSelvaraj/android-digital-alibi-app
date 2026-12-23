package com.digitalalibi.chronologer.data.model;

public enum ExtractionStatus {
    SUCCESS("Full EXIF Extracted"),
    PARTIAL("Partial EXIF (Missing GPS or Timestamp)"),
    NO_EXIF("No EXIF Headers Found"),
    FAILED("Extraction Failed / Unreadable");

    public final String label;

    ExtractionStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
