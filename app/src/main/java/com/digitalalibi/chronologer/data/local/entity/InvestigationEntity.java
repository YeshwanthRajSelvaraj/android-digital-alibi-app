package com.digitalalibi.chronologer.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "investigations")
public class InvestigationEntity {

    @PrimaryKey
    @NonNull
    public String investigationId;

    public String title;
    public String caseReference;
    public String notes;
    public double crimeSceneLatitude;
    public double crimeSceneLongitude;
    public long incidentStart;
    public long incidentEnd;
    public double radiusMeters;
    public long createdAt;
    public long updatedAt;
    public String status;

    public InvestigationEntity(
            @NonNull String investigationId,
            String title,
            String caseReference,
            String notes,
            double crimeSceneLatitude,
            double crimeSceneLongitude,
            long incidentStart,
            long incidentEnd,
            double radiusMeters,
            long createdAt,
            long updatedAt,
            String status
    ) {
        this.investigationId = investigationId;
        this.title = title;
        this.caseReference = caseReference;
        this.notes = notes != null ? notes : "";
        this.crimeSceneLatitude = crimeSceneLatitude;
        this.crimeSceneLongitude = crimeSceneLongitude;
        this.incidentStart = incidentStart;
        this.incidentEnd = incidentEnd;
        this.radiusMeters = radiusMeters;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.status = status != null ? status : "ACTIVE";
    }
}
