package com.digitalalibi.chronologer.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;
import com.digitalalibi.chronologer.data.model.ExtractionStatus;
import com.digitalalibi.chronologer.data.model.TimestampSource;

@Entity(
    tableName = "evidence_records",
    indices = {
        @Index("investigationId"),
        @Index("mediaUri"),
        @Index("captureTimestamp")
    }
)
public class EvidenceRecordEntity {

    @PrimaryKey
    @NonNull
    public String evidenceId;

    public String investigationId;
    public String mediaUri;
    public long mediaStoreId;
    public String displayName;
    public Long captureTimestamp;

    @ColumnInfo(name = "captureTimestampSource")
    public String captureTimestampSourceStr;

    public String alternateTimestamps;
    public Double latitude;
    public Double longitude;
    public Double altitude;
    public String cameraMake;
    public String cameraModel;
    public int imageWidth;
    public int imageHeight;
    public int orientation;
    public String software;
    public String mimeType;
    public long fileSizeBytes;
    public String sha256;
    public Long hashTimestamp;

    @ColumnInfo(name = "extractionStatus")
    public String extractionStatusStr;

    public String extractionError;
    public long indexedAt;
    public boolean isSimulated;

    public EvidenceRecordEntity(
            @NonNull String evidenceId,
            String investigationId,
            String mediaUri,
            long mediaStoreId,
            String displayName,
            Long captureTimestamp,
            String captureTimestampSourceStr,
            String alternateTimestamps,
            Double latitude,
            Double longitude,
            Double altitude,
            String cameraMake,
            String cameraModel,
            int imageWidth,
            int imageHeight,
            int orientation,
            String software,
            String mimeType,
            long fileSizeBytes,
            String sha256,
            Long hashTimestamp,
            String extractionStatusStr,
            String extractionError,
            long indexedAt,
            boolean isSimulated
    ) {
        this.evidenceId = evidenceId;
        this.investigationId = investigationId;
        this.mediaUri = mediaUri;
        this.mediaStoreId = mediaStoreId;
        this.displayName = displayName;
        this.captureTimestamp = captureTimestamp;
        this.captureTimestampSourceStr = captureTimestampSourceStr != null ? captureTimestampSourceStr : "NONE";
        this.alternateTimestamps = alternateTimestamps != null ? alternateTimestamps : "";
        this.latitude = latitude;
        this.longitude = longitude;
        this.altitude = altitude;
        this.cameraMake = cameraMake;
        this.cameraModel = cameraModel;
        this.imageWidth = imageWidth;
        this.imageHeight = imageHeight;
        this.orientation = orientation;
        this.software = software;
        this.mimeType = mimeType != null ? mimeType : "image/jpeg";
        this.fileSizeBytes = fileSizeBytes;
        this.sha256 = sha256;
        this.hashTimestamp = hashTimestamp;
        this.extractionStatusStr = extractionStatusStr != null ? extractionStatusStr : "SUCCESS";
        this.extractionError = extractionError;
        this.indexedAt = indexedAt;
        this.isSimulated = isSimulated;
    }

    @Ignore
    public EvidenceRecordEntity(
            @NonNull String evidenceId,
            String investigationId,
            String mediaUri,
            long mediaStoreId,
            String displayName,
            Long captureTimestamp,
            TimestampSource captureTimestampSource,
            String alternateTimestamps,
            Double latitude,
            Double longitude,
            Double altitude,
            String cameraMake,
            String cameraModel,
            int imageWidth,
            int imageHeight,
            int orientation,
            String software,
            String mimeType,
            long fileSizeBytes,
            String sha256,
            Long hashTimestamp,
            ExtractionStatus extractionStatus,
            String extractionError,
            long indexedAt,
            boolean isSimulated
    ) {
        this(
            evidenceId,
            investigationId,
            mediaUri,
            mediaStoreId,
            displayName,
            captureTimestamp,
            captureTimestampSource != null ? captureTimestampSource.name() : "NONE",
            alternateTimestamps,
            latitude,
            longitude,
            altitude,
            cameraMake,
            cameraModel,
            imageWidth,
            imageHeight,
            orientation,
            software,
            mimeType,
            fileSizeBytes,
            sha256,
            hashTimestamp,
            extractionStatus != null ? extractionStatus.name() : "SUCCESS",
            extractionError,
            indexedAt,
            isSimulated
        );
    }

    public TimestampSource getCaptureTimestampSource() {
        try {
            return TimestampSource.valueOf(captureTimestampSourceStr);
        } catch (Exception e) {
            return TimestampSource.NONE;
        }
    }

    public ExtractionStatus getExtractionStatus() {
        try {
            return ExtractionStatus.valueOf(extractionStatusStr);
        } catch (Exception e) {
            return ExtractionStatus.FAILED;
        }
    }
}
