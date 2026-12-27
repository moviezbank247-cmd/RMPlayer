package com.rmplayer.app

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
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
    private lateinit var folderTitle: TextView
    private lateinit var libraryInfo: TextView
    private lateinit var filters: LinearLayout
    private var currentFolder: DocumentFile? = null
    private var selectedFilter = "all"

    private val bg = Color.rgb(9, 11, 26)
    private val surface = Color.rgb(20, 23, 43)
    private val purple = Color.rgb(139, 92, 246)
    private val cyan = Color.rgb(34, 211, 238)
    private val white = Color.WHITE
    private val muted = Color.rgb(148, 163, 184)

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
            selectedFilter = "all"
            showFolder()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        window.statusBarColor = bg
        window.navigationBarColor = bg

        player = ExoPlayer.Builder(this).build()
        buildUi()

        playerView.player = player
        player?.addListener(object : Player.Listener {
            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                Toast.makeText(
                    this@MainActivity,
                    "এই ফাইলটি চালানো যাচ্ছে না",
                    Toast.LENGTH_LONG
                ).show()
            }
        })
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun shape(color: Int, radius: Int = 18): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }

    private fun text(
        value: String,
        size: Float,
        color: Int = white,
        bold: Boolean = false
    ) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(color)
        if (bold) setTypeface(null, Typeface.BOLD)
    }

    private fun section(value: String): TextView =
        text(value, 19f, white, true).apply {
            setPadding(dp(2), dp(22), dp(2), dp(10))
        }

    private fun buildUi() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            clipToPadding = false
        }

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(18), dp(20), dp(28))
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val logo = TextView(this).apply {
            text = "▶"
            textSize = 25f
            gravity = Gravity.CENTER
            setTextColor(white)
            background = shape(purple, 16)
            layoutParams = LinearLayout.LayoutParams(dp(52), dp(52))
        }

        val brand = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), 0, 0, 0)
        }
        brand.addView(text("RM PLAYER", 22f, white, true))
        brand.addView(text("YOUR MUSIC. YOUR WORLD.", 10f, cyan, true))

        header.addView(logo)
        header.addView(brand)
        content.addView(header)

        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(22), dp(20), dp(20))
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    Color.rgb(83, 48, 160),
                    Color.rgb(24, 69, 116)
                )
            ).apply { cornerRadius = dp(24).toFloat() }
        }

        hero.addView(text("WELCOME TO RM PLAYER", 11f, cyan, true))
        hero.addView(text("সব মিডিয়া, এক জায়গায়।", 23f, white, true).apply {
            setPadding(0, dp(10), 0, dp(6))
        })
        hero.addView(text("তোমার পছন্দের গান ও ভিডিও উপভোগ করো।", 13f, white))
        val heroButton = makeButton("＋  ফোল্ডার নির্বাচন করো", cyan, bg)
        val heroParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(50)
        )
        heroParams.topMargin = dp(20)
        hero.addView(heroButton, heroParams)
        heroButton.setOnClickListener { folderPicker.launch(null) }

        val heroParamsOuter = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        heroParamsOuter.topMargin = dp(24)
        content.addView(hero, heroParamsOuter)

        content.addView(section("তোমার লাইব্রেরি"))

        val cards = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        val audioCard = libraryCard("♫", "AUDIO", "গান ও অডিও", purple)
        val videoCard = libraryCard("▶", "VIDEO", "মুভি ও ভিডিও", Color.rgb(15, 111, 145))

        val cardParams = LinearLayout.LayoutParams(0, dp(112), 1f)
        cardParams.marginEnd = dp(7)
        cards.addView(audioCard, cardParams)

        val cardParams2 = LinearLayout.LayoutParams(0, dp(112), 1f)
        cardParams2.marginStart = dp(7)
        cards.addView(videoCard, cardParams2)

        content.addView(cards)

        libraryInfo = text(
            "মিডিয়া দেখতে প্রথমে একটি ফোল্ডার নির্বাচন করো।",
            12f, muted
        ).apply {
            setPadding(dp(2), dp(12), dp(2), 0)
        }
        content.addView(libraryInfo)

        content.addView(section("এখন চলছে"))

        playerView = PlayerView(this).apply {
            useController = true
            visibility = View.GONE
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(220)
            )
            background = shape(surface)
        }
        content.addView(playerView)

        content.addView(section("ফোল্ডারের মিডিয়া"))

        folderTitle = text("কোনো ফোল্ডার নির্বাচন করা হয়নি", 12f, muted)
        content.addView(folderTitle)

        filters = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(12), 0, dp(8))
        }

        filters.addView(filterButton("সব", "all"))
        filters.addView(filterButton("♫ অডিও", "audio"))
        filters.addView(filterButton("▶ ভিডিও", "video"))
        content.addView(filters)

        list = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        content.addView(list)

        scroll.addView(content)
        root.addView(scroll)
        setContentView(root)

        audioCard.setOnClickListener {
            if (currentFolder == null) folderPicker.launch(null)
            else {
                selectedFilter = "audio"
                showFolder()
            }
        }

        videoCard.setOnClickListener {
            if (currentFolder == null) folderPicker.launch(null)
            else {
                selectedFilter = "video"
                showFolder()
            }
        }
    }

    private fun libraryCard(
        symbol: String,
        title: String,
        subtitle: String,
        color: Int
    ): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), dp(12), dp(12), dp(12))
            background = shape(surface, 20)
            addView(text(symbol, 25f, color, true))
            addView(text(title, 14f, white, true).apply {
                setPadding(0, dp(5), 0, dp(2))
            })
            addView(text(subtitle, 11f, muted))
        }
    }

    private fun makeButton(
        label: String,
        color: Int,
        textColor: Int
    ) = TextView(this).apply {
        text = label
        textSize = 14f
        gravity = Gravity.CENTER
        setTextColor(textColor)
        setTypeface(null, Typeface.BOLD)
        background = shape(color, 14)
        isClickable = true
        isFocusable = true
    }

    private fun filterButton(label: String, filter: String): TextView {
        return makeButton(
            label,
            if (selectedFilter == filter) purple else surface,
            white
        ).apply {
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, dp(38)
            )
            params.marginEnd = dp(8)
            setPadding(dp(14), 0, dp(14), 0)
            layoutParams = params
            setOnClickListener {
                selectedFilter = filter
                showFolder()
            }
        }
    }

    private fun refreshFilters() {
        filters.removeAllViews()
        filters.addView(filterButton("সব", "all"))
        filters.addView(filterButton("♫ অডিও", "audio"))
        filters.addView(filterButton("▶ ভিডিও", "video"))
    }

    private fun showFolder() {
        list.removeAllViews()
        refreshFilters()
        val folder = currentFolder ?: return
        val entries = folder.listFiles()

        val folders = entries.filter { it.isDirectory }
            .sortedBy { it.name?.lowercase() }

        val media = entries.filter {
            it.isFile &&
                it.name?.substringAfterLast('.', "")?.lowercase() in mediaExtensions
        }.sortedBy { it.name?.lowercase() }

        val audio = media.filter {
            it.type?.startsWith("audio/") == true ||
                it.name?.substringAfterLast('.', "")?.lowercase() in
                setOf("mp3", "m4a", "aac", "wav", "ogg", "opus", "flac")
        }

        val video = media - audio.toSet()

        folderTitle.text = "📁 ${folder.name ?: "নির্বাচিত ফোল্ডার"}"

        libraryInfo.text =
            "♫ ${audio.size} টি অডিও     ▶ ${video.size} টি ভিডিও"

        folders.forEach { dir ->
            if (selectedFilter == "all") {
                val row = mediaRow("📁", dir.name ?: "নামহীন ফোল্ডার")
                row.setOnClickListener {
                    currentFolder = dir
                    selectedFilter = "all"
                    showFolder()
                }
                list.addView(row)
            }
        }

        val filtered = when (selectedFilter) {
            "audio" -> audio
            "video" -> video
            else -> media
        }

        filtered.forEach { file ->
            val isAudio = file in audio
            val row = mediaRow(
                if (isAudio) "♫" else "▶",
                file.name ?: "মিডিয়া ফাইল"
            )
            row.setOnClickListener { play(file.uri) }
            list.addView(row)
        }

        if (folders.isEmpty() && filtered.isEmpty()) {
            list.addView(text(
                "এই বিভাগে কোনো মিডিয়া পাওয়া যায়নি।",
                13f, muted
            ).apply {
                setPadding(dp(12), dp(20), dp(12), dp(20))
            })
        }
    }

    private fun mediaRow(symbol: String, title: String): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(13), dp(14), dp(13))
            background = shape(surface, 14)

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.bottomMargin = dp(8)
            layoutParams = params

            addView(text(symbol, 20f, cyan, true).apply {
                gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(dp(35), dp(35))
            })

            addView(text(title, 13f, white, true).apply {
                setPadding(dp(10), 0, 0, 0)
                maxLines = 2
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
