package edu.oregonstate.cs492.notificationsgithubsearch.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContract
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import com.google.android.material.button.MaterialButton
import edu.oregonstate.cs492.notificationsgithubsearch.R

class GitHubRepoDetailFragment : Fragment(R.layout.fragment_github_repo_detail) {
    private val args: GitHubRepoDetailFragmentArgs by navArgs()
    private val viewModel: BookmarkedReposViewModel by viewModels()

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        Log.d("GitHubRepoDetailFragment", "Notification permission granted? ${isGranted}")
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val repoNameTV = view.findViewById<TextView>(R.id.tv_repo_name)
        val repoStarsTV = view.findViewById<TextView>(R.id.tv_repo_stars)
        val repoDescriptionTV = view.findViewById<TextView>(R.id.tv_repo_description)
        val bookmarkButton = view.findViewById<MaterialButton>(R.id.button_bookmark)

        repoNameTV.text = args.repo.name
        repoStarsTV.text = args.repo.stars.toString()
        repoDescriptionTV.text = args.repo.description
        bookmarkButton.isChecked = false

        viewModel.getBookmarkedRepoByName(args.repo.name).observe(viewLifecycleOwner) { repo ->
            when (repo) {
                null -> bookmarkButton.isChecked = false
                else -> bookmarkButton.isChecked = true
            }
        }

        bookmarkButton.addOnCheckedChangeListener { _, isChecked ->
            when (isChecked) {
                true -> {
                    viewModel.addBookmarkedRepo(args.repo)
                    requestNotificationPermission()
                }
                false -> viewModel.removeBookmarkedRepo(args.repo)
            }
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val havePermission = ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.POST_NOTIFICATIONS
            )
            if (havePermission == PackageManager.PERMISSION_DENIED) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}