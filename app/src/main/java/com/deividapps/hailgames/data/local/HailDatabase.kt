package com.deividapps.hailgames.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface HailDao {
    @Query("SELECT * FROM posts ORDER BY sortOrder ASC")
    fun observePosts(): Flow<List<PostEntity>>

    @Query("SELECT * FROM catalog_games ORDER BY sortOrder ASC")
    fun observeGames(): Flow<List<GameEntity>>

    @Query("SELECT COUNT(*) FROM posts")
    suspend fun postCount(): Int

    @Query("SELECT COUNT(*) FROM catalog_games")
    suspend fun gameCount(): Int

    @Query("SELECT value FROM meta WHERE key = :key")
    suspend fun meta(key: String): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPosts(posts: List<PostEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGames(games: List<GameEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMeta(meta: MetaEntity)

    @Query("DELETE FROM posts")
    suspend fun clearPosts()

    @Query("DELETE FROM catalog_games")
    suspend fun clearGames()

    /** Troca so os artigos (refresh parcial: jogos vazios nao apagam
     *  o catalogo bom, e vice-versa). */
    @Transaction
    suspend fun replacePostsOnly(posts: List<PostEntity>, source: String) {
        clearPosts()
        upsertPosts(posts)
        upsertMeta(MetaEntity("source", source))
        upsertMeta(MetaEntity("synced_at", System.currentTimeMillis().toString()))
    }

    @Transaction
    suspend fun replaceGamesOnly(games: List<GameEntity>, source: String) {
        clearGames()
        upsertGames(games)
        upsertMeta(MetaEntity("source", source))
        upsertMeta(MetaEntity("synced_at", System.currentTimeMillis().toString()))
    }

    /** Troca atomica do cache: nunca deixa a UI com metade dos dados. */
    @Transaction
    suspend fun replaceAll(posts: List<PostEntity>, games: List<GameEntity>, source: String) {
        clearPosts()
        clearGames()
        upsertPosts(posts)
        upsertGames(games)
        upsertMeta(MetaEntity("source", source))
        upsertMeta(MetaEntity("synced_at", System.currentTimeMillis().toString()))
    }
}

@Database(
    entities = [PostEntity::class, GameEntity::class, MetaEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class HailDatabase : RoomDatabase() {
    abstract fun dao(): HailDao

    companion object {
        fun create(context: Context): HailDatabase =
            Room.databaseBuilder(context, HailDatabase::class.java, "hailgames.db")
                // Cache e reconstruivel do seed/rede: migracao destrutiva
                // aqui nao perde dado do usuario (nao ha dado do usuario).
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
    }
}
