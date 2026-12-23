package com.digitalalibi.chronologer.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import com.digitalalibi.chronologer.data.local.entity.InvestigationEntity;
import java.util.List;

@Dao
public interface InvestigationDao {

    @Query("SELECT * FROM investigations ORDER BY createdAt DESC")
    LiveData<List<InvestigationEntity>> getAllInvestigations();

    @Query("SELECT * FROM investigations ORDER BY createdAt DESC")
    List<InvestigationEntity> getAllInvestigationsSync();

    @Query("SELECT * FROM investigations WHERE investigationId = :id LIMIT 1")
    InvestigationEntity getInvestigationById(String id);

    @Query("SELECT * FROM investigations WHERE investigationId = :id LIMIT 1")
    LiveData<InvestigationEntity> observeInvestigationById(String id);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertInvestigation(InvestigationEntity investigation);

    @Update
    void updateInvestigation(InvestigationEntity investigation);

    @Query("DELETE FROM investigations WHERE investigationId = :id")
    void deleteInvestigation(String id);

    @Query("DELETE FROM investigations")
    void clearAll();
}
