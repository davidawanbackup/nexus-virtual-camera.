package id.mejabundar.nexusvirtualcamera

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

class MainActivity : AppCompatActivity() {
    private lateinit var cameraView: PreviewView
    private lateinit var playerView: PlayerView
    private lateinit var status: TextView
    private lateinit var report: TextView
    private var cameraProvider: ProcessCameraProvider? = null
    private var previewPlayer: ExoPlayer? = null
    private var selectedUri: Uri? = null
    private var facing = CameraSelector.LENS_FACING_BACK
    private var loop = true

    private val picker = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            selectedUri = uri
            try { contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            catch (_: SecurityException) {}
            showVideo(uri)
        }
    }
    private val cameraPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) {
        if (it) startCamera() else status.text = "Camera permission denied"
    }
    private val notificationPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) {}

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        cameraView = findViewById(R.id.cameraPreview)
        playerView = findViewById(R.id.videoPlayerView)
        status = findViewById(R.id.statusText)
        report = findViewById(R.id.compatibilityText)
        report.text = compatibilityReport()

        findViewById<Button>(R.id.pickButton).setOnClickListener { picker.launch(arrayOf("video/*")) }
        findViewById<Button>(R.id.liveButton).setOnClickListener {
            stopPreview()
            playerView.visibility = View.GONE
            cameraView.visibility = View.VISIBLE
            requestCamera()
        }
        findViewById<Button>(R.id.switchButton).setOnClickListener {
            facing = if (facing == CameraSelector.LENS_FACING_BACK)
                CameraSelector.LENS_FACING_FRONT else CameraSelector.LENS_FACING_BACK
            requestCamera()
        }
        findViewById<Button>(R.id.loopButton).setOnClickListener {
            loop = !loop
            previewPlayer?.repeatMode = if (loop) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
            findViewById<Button>(R.id.loopButton).text = if (loop) "Loop: ON" else "Loop: OFF"
        }
        findViewById<Button>(R.id.backgroundButton).setOnClickListener {
            val uri = selectedUri
            if (uri == null) Toast.makeText(this, "Pilih video dahulu", Toast.LENGTH_SHORT).show()
            else {
                if (Build.VERSION.SDK_INT >= 33 &&
                    ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
                    notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                val service = Intent(this, MediaPlaybackService::class.java).apply {
                    action = MediaPlaybackService.PLAY
                    putExtra(MediaPlaybackService.URI_KEY, uri.toString())
                    putExtra(MediaPlaybackService.LOOP_KEY, loop)
                }
                ContextCompat.startForegroundService(this, service)
                status.text = "BACKGROUND MEDIA ENGINE STARTED"
            }
        }
        findViewById<Button>(R.id.stopBackgroundButton).setOnClickListener {
            startService(Intent(this, MediaPlaybackService::class.java).setAction(MediaPlaybackService.STOP))
            status.text = "BACKGROUND ENGINE STOPPED"
        }
        requestCamera()
    }

    private fun compatibilityReport(): String {
        val feature = packageManager.hasSystemFeature("android.software.virtual_device")
        val manager = if (Build.VERSION.SDK_INT >= 31) getSystemService("virtualdevice") != null else false
        return "DEVICE CHECK • Android ${Build.VERSION.RELEASE} / SDK ${Build.VERSION.SDK_INT}\n" +
            "Virtual Device feature: ${if (feature) "advertised" else "not advertised"}\n" +
            "VirtualDeviceManager service: ${if (manager) "present" else "not exposed"}\n" +
            "System-wide virtual camera: NOT CONFIRMED"
    }

    private fun requestCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
            startCamera()
        else cameraPermission.launch(Manifest.permission.CAMERA)
    }

    private fun startCamera() {
        val future = ProcessCameraProvider.getInstance(this)
        future.addListener({
            try {
                val provider = future.get()
                cameraProvider = provider
                val preview = Preview.Builder().build().also { it.setSurfaceProvider(cameraView.surfaceProvider) }
                provider.unbindAll()
                provider.bindToLifecycle(this, CameraSelector.Builder().requireLensFacing(facing).build(), preview)
                cameraView.visibility = View.VISIBLE
                playerView.visibility = View.GONE
                status.text = if (facing == CameraSelector.LENS_FACING_BACK) "LIVE • REAR CAMERA" else "LIVE • FRONT CAMERA"
            } catch (e: Exception) { status.text = "Camera error: ${e.localizedMessage}" }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun showVideo(uri: Uri) {
        cameraProvider?.unbindAll()
        cameraView.visibility = View.GONE
        playerView.visibility = View.VISIBLE
        stopPreview()
        previewPlayer = ExoPlayer.Builder(this).build().also {
            playerView.player = it
            it.repeatMode = if (loop) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
            it.setMediaItem(MediaItem.fromUri(uri))
            it.prepare()
            it.playWhenReady = true
        }
        status.text = "GALLERY VIDEO PREVIEW"
    }

    private fun stopPreview() {
        previewPlayer?.release()
        previewPlayer = null
        playerView.player = null
    }

    override fun onDestroy() {
        cameraProvider?.unbindAll()
        stopPreview()
        super.onDestroy()
    }
}
