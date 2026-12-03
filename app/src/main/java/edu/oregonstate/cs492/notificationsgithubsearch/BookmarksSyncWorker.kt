package edu.oregonstate.cs492.notificationsgithubsearch

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.os.bundleOf
import androidx.navigation.NavDeepLinkBuilder
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import edu.oregonstate.cs492.notificationsgithubsearch.data.AppDatabase
import edu.oregonstate.cs492.notificationsgithubsearch.data.BookmarkedReposRepository
import edu.oregonstate.cs492.notificationsgithubsearch.data.GitHubRepo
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
    private val notificationManager = NotificationManagerCompat.from(applicationContext)

    override suspend fun doWork(): Result {
        val bookmarkedRepos = bookmarkedReposRepository.getAllBookmarkedReposOnce()
        for (repo in bookmarkedRepos) {
            Log.d("BookmarksSyncWorker", "fetching updated data for ${repo.name}")
            val repoResult = gitHubReposRepository.loadRepo(repo.name)
            if (repoResult.isSuccess) {
                bookmarkedReposRepository.updateBookmarkedRepo(
                    repoResult.getOrThrow()
                )
                if (notificationManager.areNotificationsEnabled()) {
                    sendNotification(repo)
                }
            }
        }
        return Result.success()
    }

    private fun sendNotification(repo: GitHubRepo) {
        val args = Bundle().also {
            it.putSerializable("repo", repo)
        }
        val pendingIntent = NavDeepLinkBuilder(applicationContext)
            .setGraph(R.navigation.main_nav_graph)
            .setDestination(R.id.repo_detail)
            .setArguments(args)
            .createPendingIntent()

        val builder = NotificationCompat.Builder(
            applicationContext,
            applicationContext.getString(R.string.notification_stars_channel)
        )
            .setSmallIcon(R.drawable.ic_github_logo)
            .setContentTitle(applicationContext.getString(
                R.string.notification_stars_title,
                repo.name
            ))
            .setContentText(applicationContext.getString(
                R.string.notification_stars_text,
                repo.name,
                repo.stars
            ))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        notificationManager.notify(
            repo.name.hashCode(),
            builder.build()
        )
    }
}