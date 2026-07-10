package com.darkrps.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "ALTER TABLE opponents ADD COLUMN isQuickSession INTEGER NOT NULL DEFAULT 0",
        )
    }
}

val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "ALTER TABLE opponents ADD COLUMN gender TEXT NOT NULL DEFAULT 'UNKNOWN'",
        )
        db.execSQL(
            "ALTER TABLE opponents ADD COLUMN ageGroup TEXT NOT NULL DEFAULT 'UNKNOWN'",
        )
    }
}

val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE opponents ADD COLUMN frequencyWeight REAL")
        db.execSQL("ALTER TABLE opponents ADD COLUMN recentTrendWeight REAL")
        db.execSQL("ALTER TABLE opponents ADD COLUMN patternWeight REAL")
    }
}

val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "ALTER TABLE games ADD COLUMN recordingMode TEXT NOT NULL DEFAULT 'FOLLOW_AI'",
        )
    }
}
