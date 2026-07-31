package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BodhikijDao {
    // Bookmarks
    @Query("SELECT * FROM bookmarks ORDER BY timestamp DESC")
    fun getAllBookmarks(): Flow<List<BookmarkEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE id = :id)")
    fun isBookmarked(id: String): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE id = :id")
    suspend fun deleteBookmarkById(id: String)

    // Notes
    @Query("SELECT * FROM notes ORDER BY timestamp DESC")
    fun getAllNotes(): Flow<List<NoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: NoteEntity): Long

    @Delete
    suspend fun deleteNote(note: NoteEntity)

    // Precept Logs
    @Query("SELECT * FROM precept_logs ORDER BY dateIso DESC LIMIT 30")
    fun getRecentPreceptLogs(): Flow<List<PreceptLogEntity>>

    @Query("SELECT * FROM precept_logs WHERE dateIso = :dateIso LIMIT 1")
    suspend fun getPreceptLogByDate(dateIso: String): PreceptLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPreceptLog(log: PreceptLogEntity)
}
