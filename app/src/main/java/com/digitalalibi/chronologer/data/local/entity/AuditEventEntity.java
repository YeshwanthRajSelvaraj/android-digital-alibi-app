package com.digitalalibi.chronologer.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;
import com.digitalalibi.chronologer.data.model.AuditActionType;

@Entity(
    tableName = "audit_events",
    indices = {
        @Index("investigationId"),
        @Index("eventTimestamp")
    }
)
public class AuditEventEntity {

    @PrimaryKey
    @NonNull
    public String eventId;

    public String investigationId;
    public String evidenceId;

    @ColumnInfo(name = "eventType")
    public String eventTypeStr;

    public long eventTimestamp;
    public String details;

    public AuditEventEntity(
            @NonNull String eventId,
            String investigationId,
            String evidenceId,
            String eventTypeStr,
            long eventTimestamp,
            String details
    ) {
        this.eventId = eventId;
        this.investigationId = investigationId;
        this.evidenceId = evidenceId;
        this.eventTypeStr = eventTypeStr;
        this.eventTimestamp = eventTimestamp;
        this.details = details != null ? details : "";
    }

    @Ignore
    public AuditEventEntity(
            @NonNull String eventId,
            String investigationId,
            String evidenceId,
            AuditActionType eventType,
            long eventTimestamp,
            String details
    ) {
        this(
            eventId,
            investigationId,
            evidenceId,
            eventType != null ? eventType.name() : AuditActionType.INVESTIGATION_CREATED.name(),
            eventTimestamp,
            details
        );
    }

    @Ignore
    public AuditEventEntity(
            @NonNull String eventId,
            String investigationId,
            AuditActionType eventType,
            long eventTimestamp,
            String details
    ) {
        this(
            eventId,
            investigationId,
            null,
            eventType != null ? eventType.name() : AuditActionType.INVESTIGATION_CREATED.name(),
            eventTimestamp,
            details
        );
    }

    public AuditActionType getEventType() {
        try {
            return AuditActionType.valueOf(eventTypeStr);
        } catch (Exception e) {
            return AuditActionType.INVESTIGATION_CREATED;
        }
    }
}
