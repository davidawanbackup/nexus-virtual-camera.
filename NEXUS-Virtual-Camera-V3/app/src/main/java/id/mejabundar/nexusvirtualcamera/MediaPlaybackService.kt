package id.mejabundar.nexusvirtualcamera

import android.app.*
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer

class MediaPlaybackService : Service() {
    private var player: ExoPlayer? = null

    override fun onCreate() {
        super.onCreate()
        if (Build.VERSION.SDK_INT >= 26) {
            getSystemService(NotificationManager::class.java).createNotificationChannel(
                NotificationChannel(CHANNEL, "NEXUS Media Engine", NotificationManager.IMPORTANCE_LOW)
            )
        }
        player = ExoPlayer.Builder(this).build()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == STOP) {
            player?.stop()
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }
        val uri = intent?.getStringExtra(URI_KEY)
        if (intent?.action == PLAY && !uri.isNullOrBlank()) {
            startForeground(ID, notification("Playing selected gallery video"))
            player?.apply {
                setMediaItem(MediaItem.fromUri(Uri.parse(uri)))
                repeatMode = if (intent.getBooleanExtra(LOOP_KEY, true))
                    Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
                prepare()
                playWhenReady = true
            }
        } else stopSelf()
        return START_NOT_STICKY
    }

    private fun notification(message: String) = NotificationCompat.Builder(this, CHANNEL)
        .setSmallIcon(android.R.drawable.ic_media_play)
        .setContentTitle("NEXUS Media Engine")
        .setContentText(message)
        .setOngoing(true)
        .setCategory(NotificationCompat.CATEGORY_SERVICE)
        .build()

    override fun onDestroy() { player?.release(); player = null; super.onDestroy() }
    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val PLAY = "id.mejabundar.nexus.PLAY"
        const val STOP = "id.mejabundar.nexus.STOP"
        const val URI_KEY = "media_uri"
        const val LOOP_KEY = "loop"
        private const val CHANNEL = "nexus_media"
        private const val ID = 303
    }
}
