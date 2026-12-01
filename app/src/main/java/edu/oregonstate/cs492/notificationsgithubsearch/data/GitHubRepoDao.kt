package edu.oregonstate.cs492.notificationsgithubsearch.data

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface GitHubRepoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(repo: GitHubRepo)

    @Delete
    suspend fun delete(repo: GitHubRepo)

    @Update
    suspend fun update(repo: GitHubRepo)

    @Query("SELECT * FROM GitHubRepo")
    fun getAllRepos(): Flow<List<GitHubRepo>>

    @Query("SELECT * FROM GitHubRepo")
    suspend fun getAllReposOnce(): List<GitHubRepo>

    @Query("SELECT * FROM GitHubRepo WHERE name = :name LIMIT 1")
    fun getRepoByName(name: String): Flow<GitHubRepo?>
}