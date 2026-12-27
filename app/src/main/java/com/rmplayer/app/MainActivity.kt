package com.rmplayer.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.documentfile.provider.DocumentFile
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

class MainActivity : AppCompatActivity() {
    private var player: ExoPlayer? = null
    private lateinit var root: LinearLayout
    private lateinit var list: LinearLayout
    private lateinit var playerView: PlayerView
    private var currentFolder: DocumentFile? = null
    private val mediaExtensions = setOf(
        "mp3", "m4a", "aac", "wav", "ogg", "opus", "flac",
        "mp4", "m4v", "mkv", "webm", "3gp", "mov"
    )

    private val folderPicker = registerForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            contentResolver.takePersistableUriPermission(
                uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
            currentFolder = DocumentFile.fromTreeUri(this, uri)
            showFolder()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildUi()
        player = ExoPlayer.Builder(this).build()
        playerView.player = player
        player?.addListener(object : Player.Listener {
            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                Toast.makeText(this@MainActivity, "এই ফাইলটি চালানো যাচ্ছে না", Toast.LENGTH_LONG).show()
            }
        })
    }

    private fun buildUi() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 18, 18, 12)
            setBackgroundColor(0xFF10140D.toInt())
        }
        val header = TextView(this).apply {
            text = "RM Player"
            textSize = 27f
            setTextColor(0xFFC8F169.toInt())
            gravity = Gravity.CENTER_VERTICAL
            setPadding(4, 8, 4, 14)
        }
        root.addView(header)
        val choose = Button(this).apply {
            text = "ফোল্ডার নির্বাচন করুন"
            setOnClickListener { folderPicker.launch(null) }
        }
        root.addView(choose)
        playerView = PlayerView(this).apply {
            useController = true
            visibility = View.GONE
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 230
            )
        }
        root.addView(playerView)
        val section = TextView(this).apply {
            text = "ফোল্ডারের মিডিয়া"
            textSize = 18f
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(4, 16, 4, 8)
        }
        root.addView(section)
        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(list)
        setContentView(root)
    }

    private fun showFolder() {
        list.removeAllViews()
        val folder = currentFolder ?: return
        val entries = folder.listFiles()
        val folders = entries.filter { it.isDirectory }.sortedBy { it.name?.lowercase() }
        val media = entries.filter {
            it.isFile && it.name?.substringAfterLast('.', "")?.lowercase() in mediaExtensions
        }.sortedBy { it.name?.lowercase() }

        folders.forEach { dir ->
            val row = Button(this).apply {
                text = "📁 ${dir.name ?: "নামহীন ফোল্ডার"}"
                setOnClickListener {
                    currentFolder = dir
                    showFolder()
                }
            }
            list.addView(row)
        }
        media.forEach { file ->
            val row = Button(this).apply {
                text = (if (file.type?.startsWith("audio/") == true) "♫ " else "▶ ") +
                    (file.name ?: "মিডিয়া ফাইল")
                setOnClickListener { play(file.uri) }
            }
            list.addView(row)
        }
        if (folders.isEmpty() && media.isEmpty()) {
            list.addView(TextView(this).apply {
                text = "এই ফোল্ডারে সমর্থিত মিডিয়া পাওয়া যায়নি।"
                setTextColor(0xFFCCCCCC.toInt())
            })
        }
    }

    private fun play(uri: Uri) {
        playerView.visibility = View.VISIBLE
        player?.apply {
            setMediaItem(MediaItem.fromUri(uri))
            prepare()
            playWhenReady = true
        }
    }

    override fun onDestroy() {
        player?.release()
        player = null
        super.onDestroy()
    }
}
