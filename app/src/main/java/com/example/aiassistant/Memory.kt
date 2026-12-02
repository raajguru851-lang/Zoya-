package com.example.aiassistant

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "messages")
data class Msg(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val role: String,        // "user" or "assistant"
    val text: String,
    val mode: String,
    val time: Long = System.currentTimeMillis()
)

@Dao
interface MsgDao {
    @Query("SELECT * FROM messages ORDER BY id ASC") fun all(): Flow<List<Msg>>
    @Insert suspend fun insert(m: Msg)
    @Query("DELETE FROM messages") suspend fun clear()
}

@Database(entities = [Msg::class], version = 1, exportSchema = false)
abstract class AppDb : RoomDatabase() { abstract fun dao(): MsgDao }
