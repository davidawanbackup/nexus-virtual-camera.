package id.mejabundar.nexusvirtualcamera

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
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
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

class MainActivity : AppCompatActivity() {
    private lateinit var cameraPreview: PreviewView
    private lateinit var videoPlayerView: PlayerView
    private lateinit var statusText: TextView
    private var cameraProvider: ProcessCameraProvider? = null
    private var player: ExoPlayer? = null
    private var lensFacing = CameraSelector.LENS_FACING_BACK
    private var showingVideo = false

    private val videoPicker = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) playSelectedVideo(uri)
    }

    private val cameraPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startCamera()
        else statusText.text = "Izin kamera diperlukan untuk live preview."
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        cameraPreview = findViewById(R.id.cameraPreview)
        videoPlayerView = findViewById(R.id.videoPlayerView)
        statusText = findViewById(R.id.statusText)

        findViewById<Button>(R.id.startButton).setOnClickListener {
            showingVideo = false
            videoPlayerView.visibility = View.GONE
            cameraPreview.visibility = View.VISIBLE
            stopVideo()
            ensureCameraPermissionAndStart()
        }
        findViewById<Button>(R.id.switchButton).setOnClickListener {
            if (!showingVideo) {
                lensFacing = if (lensFacing == CameraSelector.LENS_FACING_BACK)
                    CameraSelector.LENS_FACING_FRONT else CameraSelector.LENS_FACING_BACK
                startCamera()
            }
        }
        findViewById<Button>(R.id.galleryButton).setOnClickListener {
            videoPicker.launch(arrayOf("video/*"))
        }
        findViewById<Button>(R.id.stopButton).setOnClickListener {
            cameraProvider?.unbindAll()
            stopVideo()
            cameraPreview.visibility = View.GONE
            videoPlayerView.visibility = View.GONE
            statusText.text = "Preview dihentikan"
        }

        ensureCameraPermissionAndStart()
    }

    private fun ensureCameraPermissionAndStart() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            == PackageManager.PERMISSION_GRANTED) {
            startCamera()
        } else {
            cameraPermission.launch(Manifest.permission.CAMERA)
        }
    }

    private fun startCamera() {
        showingVideo = false
        val future = ProcessCameraProvider.getInstance(this)
        future.addListener({
            try {
                cameraProvider = future.get()
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(cameraPreview.surfaceProvider)
                }
                val selector = CameraSelector.Builder()
                    .requireLensFacing(lensFacing)
                    .build()
                cameraProvider?.unbindAll()
                cameraProvider?.bindToLifecycle(this, selector, preview)
                cameraPreview.visibility = View.VISIBLE
                videoPlayerView.visibility = View.GONE
                statusText.text = if (lensFacing == CameraSelector.LENS_FACING_BACK)
                    "LIVE • Kamera belakang" else "LIVE • Kamera depan"
            } catch (e: Exception) {
                statusText.text = "Kamera gagal dijalankan: ${e.localizedMessage}"
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun playSelectedVideo(uri: Uri) {
        try {
            cameraProvider?.unbindAll()
            showingVideo = true
            cameraPreview.visibility = View.GONE
            videoPlayerView.visibility = View.VISIBLE
            if (player == null) {
                player = ExoPlayer.Builder(this).build().also {
                    videoPlayerView.player = it
                }
            }
            player?.setMediaItem(MediaItem.fromUri(uri))
            player?.prepare()
            player?.playWhenReady = true
            statusText.text = "VIDEO • Sumber dari galeri"
        } catch (e: Exception) {
            Toast.makeText(this, "Tidak dapat memutar video: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
        }
    }

    private fun stopVideo() {
        player?.stop()
        player?.clearMediaItems()
    }

    override fun onDestroy() {
        cameraProvider?.unbindAll()
        player?.release()
        player = null
        super.onDestroy()
    }
}
