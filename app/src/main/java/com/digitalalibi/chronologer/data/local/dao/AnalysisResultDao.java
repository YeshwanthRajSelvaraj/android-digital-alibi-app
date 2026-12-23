package com.digitalalibi.chronologer.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import com.digitalalibi.chronologer.data.local.entity.AnalysisResultEntity;
import java.util.List;

@Dao
public interface AnalysisResultDao {

    @Query("SELECT * FROM analysis_results WHERE investigationId = :investigationId")
    LiveData<List<AnalysisResultEntity>> getResultsForInvestigation(String investigationId);

    @Query("SELECT * FROM analysis_results WHERE investigationId = :investigationId")
    List<AnalysisResultEntity> getResultsListForInvestigation(String investigationId);

    @Query("SELECT * FROM analysis_results WHERE investigationId = :investigationId AND evidenceId = :evidenceId LIMIT 1")
    AnalysisResultEntity getResultForEvidence(String investigationId, String evidenceId);

    @Query("SELECT * FROM analysis_results WHERE investigationId = :investigationId AND evidenceId = :evidenceId LIMIT 1")
    LiveData<AnalysisResultEntity> observeResultForEvidence(String investigationId, String evidenceId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertResult(AnalysisResultEntity result);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<AnalysisResultEntity> results);

    @Query("DELETE FROM analysis_results WHERE investigationId = :investigationId")
    void deleteForInvestigation(String investigationId);

    @Query("DELETE FROM analysis_results")
    void clearAll();
}
