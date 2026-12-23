package com.digitalalibi.chronologer.data.model;

public enum ForensicClassification {
    TIME_AND_LOCATION_MATCH(
        "Alibi Correlation / Dual Match",
        "Image timestamp and embedded GPS fall within the crime scene temporal window and proximity radius."
    ),
    TIME_MATCH(
        "Temporal Correlation Only",
        "Image timestamp falls within incident window, but GPS is absent or outside scene radius."
    ),
    LOCATION_MATCH(
        "Geographic Correlation Only",
        "Image GPS coordinates fall within scene radius, but timestamp is outside incident window."
    ),
    NO_MATCH(
        "Non-Correlating Media",
        "Image timestamp and location fall outside configured incident criteria."
    ),
    INCOMPLETE_METADATA(
        "Inconclusive / Incomplete Metadata",
        "One or both forensic vectors (EXIF timestamp or GPS coordinates) are missing or corrupt."
    );

    public final String label;
    public final String description;

    ForensicClassification(String label, String description) {
        this.label = label;
        this.description = description;
    }

    public String getLabel() {
        return label;
    }

    public String getDescription() {
        return description;
    }
}
