package com.digitalalibi.chronologer.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;
import com.digitalalibi.chronologer.data.model.ForensicClassification;
import com.digitalalibi.chronologer.data.model.LocationMatchStatus;
import com.digitalalibi.chronologer.data.model.TimeMatchStatus;

@Entity(
    tableName = "analysis_results",
    indices = {
        @Index("investigationId"),
        @Index("evidenceId")
    }
)
public class AnalysisResultEntity {

    @PrimaryKey
    @NonNull
    public String resultId;

    public String investigationId;
    public String evidenceId;

    @ColumnInfo(name = "timeMatch")
    public String timeMatchStr;

    @ColumnInfo(name = "locationMatch")
    public String locationMatchStr;

    public Double calculatedDistanceMeters;

    @ColumnInfo(name = "classification")
    public String classificationStr;

    public long analysisTimestamp;
    public String resultDetails;

    public AnalysisResultEntity(
            @NonNull String resultId,
            String investigationId,
            String evidenceId,
            String timeMatchStr,
            String locationMatchStr,
            Double calculatedDistanceMeters,
            String classificationStr,
            long analysisTimestamp,
            String resultDetails
    ) {
        this.resultId = resultId;
        this.investigationId = investigationId;
        this.evidenceId = evidenceId;
        this.timeMatchStr = timeMatchStr;
        this.locationMatchStr = locationMatchStr;
        this.calculatedDistanceMeters = calculatedDistanceMeters;
        this.classificationStr = classificationStr;
        this.analysisTimestamp = analysisTimestamp;
        this.resultDetails = resultDetails != null ? resultDetails : "";
    }

    @Ignore
    public AnalysisResultEntity(
            @NonNull String resultId,
            String investigationId,
            String evidenceId,
            TimeMatchStatus timeMatch,
            LocationMatchStatus locationMatch,
            Double calculatedDistanceMeters,
            ForensicClassification classification,
            long analysisTimestamp,
            String resultDetails
    ) {
        this(
            resultId,
            investigationId,
            evidenceId,
            timeMatch != null ? timeMatch.name() : TimeMatchStatus.TIMESTAMP_UNAVAILABLE.name(),
            locationMatch != null ? locationMatch.name() : LocationMatchStatus.LOCATION_UNAVAILABLE.name(),
            calculatedDistanceMeters,
            classification != null ? classification.name() : ForensicClassification.INCOMPLETE_METADATA.name(),
            analysisTimestamp,
            resultDetails
        );
    }

    public TimeMatchStatus getTimeMatch() {
        try {
            return TimeMatchStatus.valueOf(timeMatchStr);
        } catch (Exception e) {
            return TimeMatchStatus.TIMESTAMP_UNAVAILABLE;
        }
    }

    public LocationMatchStatus getLocationMatch() {
        try {
            return LocationMatchStatus.valueOf(locationMatchStr);
        } catch (Exception e) {
            return LocationMatchStatus.LOCATION_UNAVAILABLE;
        }
    }

    public ForensicClassification getClassification() {
        try {
            return ForensicClassification.valueOf(classificationStr);
        } catch (Exception e) {
            return ForensicClassification.INCOMPLETE_METADATA;
        }
    }
}
