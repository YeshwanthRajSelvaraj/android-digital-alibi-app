package com.digitalalibi.chronologer.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import com.digitalalibi.chronologer.data.local.entity.AuditEventEntity;
import java.util.List;

@Dao
public interface AuditEventDao {

    @Query("SELECT * FROM audit_events WHERE investigationId = :investigationId ORDER BY eventTimestamp DESC")
    LiveData<List<AuditEventEntity>> getEventsForInvestigation(String investigationId);

    @Query("SELECT * FROM audit_events WHERE investigationId = :investigationId ORDER BY eventTimestamp DESC")
    List<AuditEventEntity> getEventsListForInvestigation(String investigationId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertEvent(AuditEventEntity event);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<AuditEventEntity> events);

    @Query("DELETE FROM audit_events WHERE investigationId = :investigationId")
    void deleteForInvestigation(String investigationId);

    @Query("DELETE FROM audit_events")
    void clearAll();
}
