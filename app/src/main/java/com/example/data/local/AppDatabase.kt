package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        ItemProgressEntity::class,
        AttemptEntity::class,
        AssessmentEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun progressDao(): ProgressDao
    abstract fun attemptDao(): AttemptDao
    abstract fun assessmentDao(): AssessmentDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE item_progress ADD COLUMN chapterId TEXT NOT NULL DEFAULT 'ch1_alphabet'"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_item_progress_chapterId ON item_progress(chapterId)"
                )
                db.execSQL(
                    "ALTER TABLE attempts ADD COLUMN chapterId TEXT NOT NULL DEFAULT 'ch1_alphabet'"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_attempts_chapterId ON attempts(chapterId)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_attempts_timestamp ON attempts(timestamp)"
                )
                db.execSQL(
                    "ALTER TABLE assessments ADD COLUMN chapterId TEXT NOT NULL DEFAULT 'ch1_alphabet'"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_assessments_chapterId ON assessments(chapterId)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_assessments_timestamp ON assessments(timestamp)"
                )
            }
        }

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "tachelhit_learning.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
