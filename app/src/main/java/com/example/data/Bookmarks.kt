package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "bookmarks", indices = [Index(value = ["suraId", "ayahId"], unique = true)])
data class BookmarkEntity(
    @PrimaryKey(autoGenerate = true) val bookmarkId: Long = 0,
    val suraId: Int,
    val ayahId: Int,
    val page: Int,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Dao
interface BookmarksDao {
    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC") fun observeAll(): Flow<List<BookmarkEntity>>
    @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE suraId=:suraId AND ayahId=:ayahId)") fun exists(suraId: Int, ayahId: Int): Flow<Boolean>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(item: BookmarkEntity)
    @Query("UPDATE bookmarks SET note=:note WHERE bookmarkId=:id") suspend fun updateNote(id: Long, note: String)
    @Query("DELETE FROM bookmarks WHERE bookmarkId=:id") suspend fun delete(id: Long)
}
