package app.logy

import android.app.Application
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import app.logy.data.LogyDatabase

class LogyApplication : Application() {
    val database by lazy {
        Room.databaseBuilder(this, LogyDatabase::class.java, "logy.db")
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
            .addCallback(object : RoomDatabase.Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    db.execSQL("INSERT OR IGNORE INTO categories (`name`, `color`) VALUES ('General', 4287339766)")
                }
            })
            .build()
    }

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS categories (`name` TEXT NOT NULL, `color` INTEGER NOT NULL, PRIMARY KEY(`name`))")
                db.execSQL("INSERT OR IGNORE INTO categories (`name`, `color`) VALUES ('General', 4287339766)")
                db.execSQL("INSERT OR IGNORE INTO categories (`name`, `color`) SELECT DISTINCT category, color FROM events WHERE category != ''")
                db.execSQL("ALTER TABLE entries ADD COLUMN duration_minutes INTEGER")
            }
        }
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE entries ADD COLUMN active INTEGER NOT NULL DEFAULT 1")
            }
        }
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE events ADD COLUMN archived INTEGER NOT NULL DEFAULT 0")
            }
        }
        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE events ADD COLUMN goal_interval_days INTEGER")
                db.execSQL("ALTER TABLE events ADD COLUMN goal_duration_minutes INTEGER")
            }
        }
        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                for (table in listOf("events", "entries")) {
                    db.execSQL("ALTER TABLE ${table} ADD COLUMN sync_id TEXT NOT NULL DEFAULT ''")
                    db.execSQL("UPDATE ${table} SET sync_id = lower(hex(randomblob(16)))")
                }
                db.execSQL("""
                    CREATE TABLE cloud_records (
                        id TEXT NOT NULL PRIMARY KEY, version TEXT, body TEXT,
                        pendingVersion TEXT, pendingBody TEXT
                    )
                """.trimIndent())
                db.execSQL("""
                    CREATE TABLE cloud_checkpoint (uid TEXT NOT NULL PRIMARY KEY, milliseconds INTEGER NOT NULL)
                """.trimIndent())
            }
        }
    }
}
