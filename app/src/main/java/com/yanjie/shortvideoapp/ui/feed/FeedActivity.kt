package com.yanjie.shortvideoapp.ui.feed

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.viewpager2.widget.ViewPager2
import com.yanjie.shortvideoapp.R
import com.yanjie.shortvideoapp.data.AuthStore
import com.yanjie.shortvideoapp.data.model.ShortVideoItem
import com.yanjie.shortvideoapp.data.network.NetworkModule
import com.yanjie.shortvideoapp.databinding.ActivityFeedBinding
import com.yanjie.shortvideoapp.ui.login.LoginActivity
import kotlinx.coroutines.launch

class FeedActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFeedBinding
    private lateinit var authStore: AuthStore
    private lateinit var adapter: VideoPagerAdapter

    private val videos = mutableListOf<ShortVideoItem>()
    private var nextCursorId: Long? = null
    private var hasMore = true
    private var loading = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFeedBinding.inflate(layoutInflater)
        setContentView(binding.root)

        authStore = AuthStore(this)
        val token = authStore.getToken()
        if (token.isNullOrBlank()) {
            routeToLogin()
            return
        }

        adapter = VideoPagerAdapter(::favoriteVideo)
        binding.videoPager.adapter = adapter
        binding.videoPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                adapter.setActivePosition(position)
                if (position >= videos.lastIndex - 2) {
                    loadVideos(loadMore = true)
                }
            }
        })

        binding.logoutButton.setOnClickListener {
            authStore.clearToken()
            routeToLogin()
        }
        binding.refreshButton.setOnClickListener {
            loadVideos(loadMore = false)
        }

        loadVideos(loadMore = false)
    }

    private fun loadVideos(loadMore: Boolean) {
        if (loading) return
        if (loadMore && !hasMore) return

        val token = authStore.getToken() ?: return
        loading = true
        if (!loadMore) {
            binding.feedProgress.visibility = View.VISIBLE
            binding.errorText.visibility = View.GONE
            hasMore = true
            nextCursorId = null
        }

        lifecycleScope.launch {
            try {
                val response = NetworkModule.authenticatedApi(token).getVideos(
                    pageSize = 20,
                    cursorId = if (loadMore) nextCursorId else null
                )
                if (response.isSuccessful) {
                    val body = response.body()
                    val newItems = body?.items.orEmpty()
                    if (!loadMore) {
                        videos.clear()
                    }
                    videos.addAll(newItems)
                    nextCursorId = body?.nextCursorId
                    hasMore = body?.hasMore == true
                    adapter.submitItems(videos)
                    adapter.setActivePosition(binding.videoPager.currentItem.coerceAtMost(videos.lastIndex.coerceAtLeast(0)))

                    if (videos.isEmpty()) {
                        binding.errorText.text = getString(R.string.error_no_videos)
                        binding.errorText.visibility = View.VISIBLE
                    } else {
                        binding.errorText.visibility = View.GONE
                    }
                } else {
                    showError("拉取视频失败：HTTP ${response.code()} ${response.errorBody()?.string().orEmpty()}")
                }
            } catch (t: Throwable) {
                showError("拉取视频失败：${t.message}")
            } finally {
                binding.feedProgress.visibility = View.GONE
                loading = false
            }
        }
    }

    private fun favoriteVideo(item: ShortVideoItem) {
        val token = authStore.getToken() ?: return
        lifecycleScope.launch {
            try {
                val response = NetworkModule.authenticatedApi(token).favorite(item.id)
                if (response.isSuccessful) {
                    item.favorited = true
                    adapter.notifyItemChanged(videos.indexOfFirst { it.id == item.id })
                } else {
                    showError("收藏失败：HTTP ${response.code()} ${response.errorBody()?.string().orEmpty()}")
                }
            } catch (t: Throwable) {
                showError("收藏失败：${t.message}")
            }
        }
    }

    private fun showError(message: String) {
        binding.errorText.text = message
        binding.errorText.visibility = View.VISIBLE
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun routeToLogin() {
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }

    override fun onPause() {
        super.onPause()
        adapter.setActivePosition(-1)
    }

    override fun onResume() {
        super.onResume()
        adapter.setActivePosition(binding.videoPager.currentItem)
    }

    override fun onDestroy() {
        binding.videoPager.adapter = null
        adapter.releasePlayers()
        super.onDestroy()
    }
}
