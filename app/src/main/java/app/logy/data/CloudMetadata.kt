package app.logy.data

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Upsert

@Entity(tableName = "cloud_records")
data class CloudRecord(
    @PrimaryKey val id: String,
    val version: String? = null,
    val body: String? = null,
    val pendingVersion: String? = null,
    val pendingBody: String? = null
)

@Entity(tableName = "cloud_checkpoint")
data class CloudCheckpoint(@PrimaryKey val uid: String, val milliseconds: Long)

@Dao
interface CloudDao {
    @Query("SELECT * FROM cloud_records") suspend fun records(): List<CloudRecord>
    @Query("SELECT * FROM cloud_checkpoint LIMIT 1") suspend fun checkpoint(): CloudCheckpoint?
    @Upsert suspend fun saveRecords(records: List<CloudRecord>)
    @Upsert suspend fun saveCheckpoint(checkpoint: CloudCheckpoint)
}
