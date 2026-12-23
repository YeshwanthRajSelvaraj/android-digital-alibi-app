package com.digitalalibi.chronologer.data.local;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import com.digitalalibi.chronologer.data.local.dao.AnalysisResultDao;
import com.digitalalibi.chronologer.data.local.dao.AuditEventDao;
import com.digitalalibi.chronologer.data.local.dao.EvidenceRecordDao;
import com.digitalalibi.chronologer.data.local.dao.InvestigationDao;
import com.digitalalibi.chronologer.data.local.entity.AnalysisResultEntity;
import com.digitalalibi.chronologer.data.local.entity.AuditEventEntity;
import com.digitalalibi.chronologer.data.local.entity.EvidenceRecordEntity;
import com.digitalalibi.chronologer.data.local.entity.InvestigationEntity;

@Database(
    entities = {
        InvestigationEntity.class,
        EvidenceRecordEntity.class,
        AnalysisResultEntity.class,
        AuditEventEntity.class
    },
    version = 1,
    exportSchema = false
)
public abstract class DigitalAlibiDatabase extends RoomDatabase {

    public abstract InvestigationDao investigationDao();
    public abstract EvidenceRecordDao evidenceRecordDao();
    public abstract AnalysisResultDao analysisResultDao();
    public abstract AuditEventDao auditEventDao();

    private static volatile DigitalAlibiDatabase INSTANCE;

    public static DigitalAlibiDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (DigitalAlibiDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                        context.getApplicationContext(),
                        DigitalAlibiDatabase.class,
                        "digital_alibi_forensics.db"
                    ).fallbackToDestructiveMigration().build();
                }
            }
        }
        return INSTANCE;
    }
}
