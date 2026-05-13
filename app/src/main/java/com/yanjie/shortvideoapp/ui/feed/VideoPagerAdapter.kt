package com.yanjie.shortvideoapp.ui.feed

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageButton
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.recyclerview.widget.RecyclerView
import com.yanjie.shortvideoapp.R
import com.yanjie.shortvideoapp.data.model.ShortVideoItem
import com.yanjie.shortvideoapp.databinding.ItemVideoPageBinding

class VideoPagerAdapter(
    private val onFavoriteClick: (ShortVideoItem) -> Unit
) : RecyclerView.Adapter<VideoPagerAdapter.VideoViewHolder>() {

    private val items = mutableListOf<ShortVideoItem>()
    private val activeHolders = linkedSetOf<VideoViewHolder>()
    private var activePosition = 0

    fun submitItems(newItems: List<ShortVideoItem>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    fun setActivePosition(position: Int) {
        activePosition = position
        activeHolders.forEach { holder ->
            holder.updatePlayback(holder.bindingAdapterPosition == activePosition)
        }
    }

    fun releasePlayers() {
        activeHolders.toList().forEach { it.releasePlayer() }
        activeHolders.clear()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VideoViewHolder {
        val binding = ItemVideoPageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VideoViewHolder(binding, onFavoriteClick)
    }

    override fun onBindViewHolder(holder: VideoViewHolder, position: Int) {
        holder.bind(items[position], position == activePosition)
    }

    override fun onViewAttachedToWindow(holder: VideoViewHolder) {
        super.onViewAttachedToWindow(holder)
        activeHolders.add(holder)
        holder.updatePlayback(holder.bindingAdapterPosition == activePosition)
    }

    override fun onViewDetachedFromWindow(holder: VideoViewHolder) {
        super.onViewDetachedFromWindow(holder)
        holder.updatePlayback(false)
        activeHolders.remove(holder)
    }

    override fun onViewRecycled(holder: VideoViewHolder) {
        holder.releasePlayer()
        activeHolders.remove(holder)
        super.onViewRecycled(holder)
    }

    override fun getItemCount(): Int = items.size

    class VideoViewHolder(
        private val binding: ItemVideoPageBinding,
        private val onFavoriteClick: (ShortVideoItem) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        private var player: ExoPlayer? = null
        private var boundItem: ShortVideoItem? = null

        fun bind(item: ShortVideoItem, shouldPlay: Boolean) {
            boundItem = item
            binding.sizeText.text = "${item.width} x ${item.height}"
            binding.formatText.text = item.format
            updateFavoriteIcon(binding.favoriteButton, item.favorited)
            binding.favoriteButton.setOnClickListener { onFavoriteClick(item) }

            val existingPlayer = player
            if (existingPlayer == null) {
                player = ExoPlayer.Builder(binding.root.context).build().apply {
                    repeatMode = Player.REPEAT_MODE_ONE
                    setMediaItem(MediaItem.fromUri(item.cdnUrl))
                    prepare()
                }
                binding.playerView.player = player
            } else {
                val currentUri = existingPlayer.currentMediaItem?.localConfiguration?.uri?.toString()
                if (currentUri != item.cdnUrl) {
                    existingPlayer.setMediaItem(MediaItem.fromUri(item.cdnUrl))
                    existingPlayer.prepare()
                }
            }

            binding.playerView.useController = true
            binding.playerView.controllerAutoShow = false
            binding.playerView.controllerHideOnTouch = true
            binding.playerView.hideController()
            binding.playerTouchOverlay.setOnClickListener {
                if (binding.playerView.isControllerFullyVisible) {
                    binding.playerView.hideController()
                } else {
                    binding.playerView.showController()
                }
            }
            updatePlayback(shouldPlay)
        }

        fun updatePlayback(shouldPlay: Boolean) {
            player?.playWhenReady = shouldPlay
            if (shouldPlay) {
                player?.play()
            } else {
                player?.pause()
            }
        }

        fun releasePlayer() {
            player?.release()
            player = null
            binding.playerView.player = null
        }

        private fun updateFavoriteIcon(button: ImageButton, favorited: Boolean) {
            button.setImageResource(
                if (favorited) android.R.drawable.btn_star_big_on
                else android.R.drawable.btn_star_big_off
            )
            button.imageTintList = android.content.res.ColorStateList.valueOf(
                binding.root.context.getColor(
                    if (favorited) android.R.color.holo_red_light else android.R.color.white
                )
            )
        }
    }
}
