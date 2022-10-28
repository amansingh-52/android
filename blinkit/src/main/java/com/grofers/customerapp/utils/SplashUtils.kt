package com.grofers.customerapp.utils

import android.animation.Animator
import android.content.Context
import android.net.Uri
import android.view.View
import androidx.lifecycle.lifecycleScope
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.PlaybackException
import com.google.android.exoplayer2.Player
import com.grofers.customerapp.databinding.ActivityHomeBinding
import com.grofers.quickdelivery.base.ViewBindingActivity
import javax.inject.Inject

/**
 * Created by shubhamgupta on 07/10/22
 */

const val SPLASH_URL = "asset:///default_splash.mp4"
const val SPLASH_ASPECT_RATIO = 0.449F

class SplashUtils @Inject constructor(private val remoteConfigUtils: RemoteConfigUtils) {

    private var player: ExoPlayer? = null
    private var splashListener: SplashListener? = null

    fun setSplashListener(splashListener: SplashListener) {
        this.splashListener = splashListener
    }

    fun startSplash(binding: ActivityHomeBinding, activity: ViewBindingActivity<*>) {
        if (remoteConfigUtils.isSplashVideoEnabled) {
            player = initializePlayer(binding, activity) {
                if (activity.isInResumedState()) {
                    splashListener?.onAnimationEnd()
                }
            }
            splashListener?.onAnimationStart()
        } else {
            binding.lottieSplash.visibility = View.VISIBLE
            binding.playerView.visibility = View.GONE
            addLottieListener(binding, activity)
        }
    }

    private fun addLottieListener(binding: ActivityHomeBinding, activity: ViewBindingActivity<*>) {
        binding.lottieSplash.addAnimatorListener(object : Animator.AnimatorListener {
            override fun onAnimationStart(p0: Animator?) {
                splashListener?.onAnimationStart()
            }

            override fun onAnimationEnd(p0: Animator?) {
                activity.lifecycleScope.launchWhenResumed {
                    binding.lottieSplash.removeAllAnimatorListeners()
                    splashListener?.onAnimationEnd()
                }
            }

            override fun onAnimationCancel(p0: Animator?) {
                activity.lifecycleScope.launchWhenResumed {
                    binding.lottieSplash.removeAllAnimatorListeners()
                    splashListener?.onAnimationEnd()
                }
            }

            override fun onAnimationRepeat(p0: Animator?) {
            }
        })
    }

    fun stopSplash(binding: ActivityHomeBinding, isFeedShown: Boolean) {
        player?.release()
        player = null
        binding.playerView.visibility = View.GONE
        binding.playerView.removeAllViews()
        if (!isFeedShown) {
            splashListener?.onAnimationEnd()
        }
        binding.lottieSplash.cancelAnimation()
        binding.lottieSplash.visibility = View.GONE
    }

    private fun initializePlayer(
        binding: ActivityHomeBinding,
        context: Context,
        onPlaybackEnd: () -> Unit
    ): ExoPlayer? {
        player = ExoPlayer.Builder(context).build()
        binding.playerView.player = player
        binding.aspectRatioLayout.setAspectRatio(SPLASH_ASPECT_RATIO)
        val videoUri = Uri.parse(SPLASH_URL)
        val mediaItem: MediaItem = MediaItem.fromUri(videoUri)
        // Set the media item to be played.
        player?.setMediaItem(mediaItem)
        // Prepare the player.
        player?.prepare()
        binding.playerView.setKeepContentOnPlayerReset(true)
        // Start the playback.
        binding.playerView.player?.addListener(playbackListener(binding, onPlaybackEnd))

        player?.playWhenReady = true
        return player
    }

    private fun playbackListener(
        binding: ActivityHomeBinding,
        onPlaybackEnd: () -> Unit
    ) = object : Player.Listener {
        override fun onPlaybackStateChanged(playbackState: Int) {
            super.onPlaybackStateChanged(playbackState)
            when (playbackState) {
                Player.STATE_READY -> {
                    binding.playerView.player?.playWhenReady = true
                }
                Player.STATE_ENDED -> {
                    binding.playerView.player?.removeListener(this)
                    onPlaybackEnd()
                }
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            super.onPlayerError(error)
            binding.lottieSplash.visibility = View.VISIBLE
            binding.lottieSplash.playAnimation()
            binding.playerView.player?.removeListener(this)
        }
    }

}

interface SplashListener {
    fun onAnimationStart()
    fun onAnimationEnd()
}