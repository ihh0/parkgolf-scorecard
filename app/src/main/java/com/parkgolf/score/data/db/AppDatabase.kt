package com.parkgolf.score.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.parkgolf.score.data.db.entity.CourseEntity
import com.parkgolf.score.data.db.entity.RoundEntity
import com.parkgolf.score.data.db.entity.VenueEntity

@Database(
    entities = [VenueEntity::class, CourseEntity::class, RoundEntity::class],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun venueDao(): VenueDao
    abstract fun courseDao(): CourseDao
    abstract fun roundDao(): RoundDao
}

/** v1→v2: rounds에 수정 일시(nullable) 컬럼 추가. 기존 데이터 보존. */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE rounds ADD COLUMN lastEditedAt INTEGER")
    }
}
