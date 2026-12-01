package edu.oregonstate.cs492.notificationsgithubsearch

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import edu.oregonstate.cs492.notificationsgithubsearch.data.AppDatabase
import edu.oregonstate.cs492.notificationsgithubsearch.data.BookmarkedReposRepository
import edu.oregonstate.cs492.notificationsgithubsearch.data.GitHubReposRepository
import edu.oregonstate.cs492.notificationsgithubsearch.data.GitHubService

class BookmarksSyncWorker(
    context: Context,
    parameters: WorkerParameters
) : CoroutineWorker(context, parameters) {
    private val bookmarkedReposRepository = BookmarkedReposRepository(
        AppDatabase.getInstance(context).gitHubRepoDao()
    )
    private val gitHubReposRepository = GitHubReposRepository(
        GitHubService.create()
    )

    override suspend fun doWork(): Result {
        val bookmarkedRepos = bookmarkedReposRepository.getAllBookmarkedReposOnce()
        for (repo in bookmarkedRepos) {
            Log.d("BookmarksSyncWorker", "fetching updated data for ${repo.name}")
            val repoResult = gitHubReposRepository.loadRepo(repo.name)
            if (repoResult.isSuccess) {
                bookmarkedReposRepository.updateBookmarkedRepo(
                    repoResult.getOrThrow()
                )
            }
        }
        return Result.success()
    }
}