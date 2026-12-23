package com.digitalalibi.chronologer.data.model;

public enum TimestampSource {
    EXIF_DATE_TIME_ORIGINAL("EXIF DateTimeOriginal (Capture)", true),
    EXIF_DATE_TIME_DIGITIZED("EXIF DateTimeDigitized (Digitized)", true),
    EXIF_DATE_TIME("EXIF DateTime (Modified in Camera)", true),
    MEDIASTORE_DATE_TAKEN("MediaStore Date Taken (OS Index)", false),
    MEDIASTORE_DATE_MODIFIED("MediaStore Date Modified (Fallback File TS)", false),
    NONE("Unavailable", false);

    public final String label;
    public final boolean isDirectExif;

    TimestampSource(String label, boolean isDirectExif) {
        this.label = label;
        this.isDirectExif = isDirectExif;
    }

    public String getLabel() {
        return label;
    }

    public boolean isDirectExif() {
        return isDirectExif;
    }
}
