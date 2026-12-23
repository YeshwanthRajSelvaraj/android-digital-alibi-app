package com.digitalalibi.chronologer.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import com.digitalalibi.chronologer.data.local.entity.EvidenceRecordEntity;
import java.util.List;

@Dao
public interface EvidenceRecordDao {

    @Query("SELECT * FROM evidence_records WHERE investigationId = :investigationId ORDER BY captureTimestamp DESC")
    LiveData<List<EvidenceRecordEntity>> getEvidenceForInvestigation(String investigationId);

    @Query("SELECT * FROM evidence_records WHERE investigationId = :investigationId ORDER BY captureTimestamp DESC")
    List<EvidenceRecordEntity> getEvidenceListForInvestigation(String investigationId);

    @Query("SELECT * FROM evidence_records WHERE evidenceId = :evidenceId LIMIT 1")
    EvidenceRecordEntity getEvidenceById(String evidenceId);

    @Query("SELECT * FROM evidence_records WHERE evidenceId = :evidenceId LIMIT 1")
    LiveData<EvidenceRecordEntity> observeEvidenceById(String evidenceId);

    @Query("SELECT * FROM evidence_records WHERE investigationId = :investigationId AND mediaUri = :mediaUri LIMIT 1")
    EvidenceRecordEntity getEvidenceByUri(String investigationId, String mediaUri);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertEvidence(EvidenceRecordEntity evidence);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<EvidenceRecordEntity> evidenceList);

    @Update
    void updateEvidence(EvidenceRecordEntity evidence);

    @Query("SELECT COUNT(*) FROM evidence_records WHERE investigationId = :investigationId")
    LiveData<Integer> getCountForInvestigation(String investigationId);

    @Query("DELETE FROM evidence_records WHERE investigationId = :investigationId")
    void deleteForInvestigation(String investigationId);

    @Query("DELETE FROM evidence_records")
    void clearAll();
}
