package com.s1lverarch.noor.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "cached_ayahs")
data class CachedAyahEntity(
  @PrimaryKey val id: String,
  val surahNumber: Int,
  val ayahNumber: Int,
  val edition: String,
  val arabicText: String,
  val translatedText: String,
  val juz: Int,
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
  @PrimaryKey val id: String,
  val surahNumber: Int,
  val ayahNumber: Int,
  val surahName: String,
  val arabicPreview: String,
  val createdAt: Long = System.currentTimeMillis(),
)

@Dao
interface QuranDao {
  @Query(
    "SELECT * FROM cached_ayahs WHERE surahNumber = :surahNumber AND edition = :edition ORDER BY ayahNumber ASC"
  )
  suspend fun getSurahAyahs(surahNumber: Int, edition: String): List<CachedAyahEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAyahs(ayahs: List<CachedAyahEntity>)

  @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
  fun getAllBookmarks(): Flow<List<BookmarkEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertBookmark(bookmark: BookmarkEntity)

  @Query("DELETE FROM bookmarks WHERE id = :id")
  suspend fun deleteBookmark(id: String)
}

@Database(
  entities = [CachedAyahEntity::class, BookmarkEntity::class],
  version = 1,
  exportSchema = false,
)
abstract class QuranDatabase : RoomDatabase() {
  abstract fun quranDao(): QuranDao

  companion object {
    @Volatile private var instance: QuranDatabase? = null

    fun getInstance(context: Context): QuranDatabase {
      return instance
        ?: synchronized(this) {
          instance
            ?: Room.databaseBuilder(
                context.applicationContext,
                QuranDatabase::class.java,
                "noor_quran.db",
              )
              .build()
              .also { instance = it }
        }
    }
  }
}
