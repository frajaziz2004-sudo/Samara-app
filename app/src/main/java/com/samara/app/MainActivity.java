package com.samara.app

import android.media.MediaPlayer
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.SeekBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

data class Song(
    val id: Int,
    val title: String,
    val artist: String,
    val coverResId: Int,
    val rawResId: Int
)

class MainActivity : AppCompatActivity() {

    private var mediaPlayer: MediaPlayer? = null
    private var currentIndex = 0
    private var isShuffle = false
    private var isRepeat = false
    private var isSeeking = false

    private lateinit var rvSongs: RecyclerView
    private lateinit var ivCover: ImageView
    private lateinit var tvTitle: TextView
    private lateinit var tvArtist: TextView
    private lateinit var seekBar: SeekBar
    private lateinit var btnPlayPause: ImageButton
    private lateinit var btnPrev: ImageButton
    private lateinit var btnNext: ImageButton
    private lateinit var btnShuffle: ImageButton
    private lateinit var btnRepeat: ImageButton

    private val songs: List<Song> by lazy {
        // بدّل أسماء الصور والملفات في res/drawable و res/raw حسب مشروعك
        listOf(
            Song(1, "Track 01", "Samara", R.drawable.cover_1, R.raw.song_1),
            Song(2, "Track 02", "Samara", R.drawable.cover_2, R.raw.song_2),
            Song(3, "Track 03", "Samara", R.drawable.cover_3, R.raw.song_3)
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        rvSongs = findViewById(R.id.rvSongs)
        ivCover = findViewById(R.id.ivCover)
        tvTitle = findViewById(R.id.tvTitle)
        tvArtist = findViewById(R.id.tvArtist)
        seekBar = findViewById(R.id.seekBar)
        btnPlayPause = findViewById(R.id.btnPlayPause)
        btnPrev = findViewById(R.id.btnPrev)
        btnNext = findViewById(R.id.btnNext)
        btnShuffle = findViewById(R.id.btnShuffle)
        btnRepeat = findViewById(R.id.btnRepeat)

        rvSongs.layoutManager = LinearLayoutManager(this)
        rvSongs.adapter = SongAdapter(songs) { index ->
            playSongAt(index)
        }

        btnPlayPause.setOnClickListener { togglePlayPause() }
        btnNext.setOnClickListener { playNext() }
        btnPrev.setOnClickListener { playPrev() }
        btnShuffle.setOnClickListener {
            isShuffle = !isShuffle
            btnShuffle.alpha = if (isShuffle) 1.0f else 0.5f
        }
        btnRepeat.setOnClickListener {
            isRepeat = !isRepeat
            btnRepeat.alpha = if (isRepeat) 1.0f else 0.5f
        }

        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) mediaPlayer?.seekTo(progress)
            }
            override fun onStartTrackingTouch(sb: SeekBar?) { isSeeking = true }
            override fun onStopTrackingTouch(sb: SeekBar?) { isSeeking = false }
        })

        if (songs.isNotEmpty()) {
            bindSongUi(songs[0])
        }
    }

    private fun bindSongUi(song: Song) {
        tvTitle.text = song.title
        tvArtist.text = song.artist
        ivCover.setImageResource(song.coverResId)
    }

    private fun playSongAt(index: Int) {
        if (songs.isEmpty()) return
        currentIndex = (index + songs.size) % songs.size
        val song = songs[currentIndex]

        bindSongUi(song)
        releasePlayer()

        mediaPlayer = MediaPlayer.create(this, song.rawResId)?.apply {
            seekBar.max = duration
            seekBar.progress = 0
            setOnCompletionListener {
                if (isRepeat) {
                    playSongAt(currentIndex)
                } else {
                    playNext()
                }
            }
            start()
        }

        updatePlayIcon(true)
        startProgressLoop()
    }

    private fun togglePlayPause() {
        val player = mediaPlayer
        if (player == null) {
            playSongAt(currentIndex)
            return
        }
        if (player.isPlaying) {
            player.pause()
            updatePlayIcon(false)
        } else {
            player.start()
            updatePlayIcon(true)
            startProgressLoop()
        }
    }

    private fun playNext() {
        if (songs.isEmpty()) return
        val nextIndex = if (isShuffle && songs.size > 1) {
            var rnd = (songs.indices).random()
            if (rnd == currentIndex) rnd = (currentIndex + 1) % songs.size
            rnd
        } else {
            currentIndex + 1
        }
        playSongAt(nextIndex)
    }

    private fun playPrev() {
        playSongAt(currentIndex - 1)
    }

    private fun updatePlayIcon(playing: Boolean) {
        btnPlayPause.setImageResource(
            if (playing) android.R.drawable.ic_media_pause
            else android.R.drawable.ic_media_play
        )
    }

    private fun startProgressLoop() {
        seekBar.postDelayed(object : Runnable {
            override fun run() {
                val player = mediaPlayer ?: return
                if (player.isPlaying && !isSeeking) {
                    seekBar.progress = player.currentPosition
                    seekBar.postDelayed(this, 500)
                }
            }
        }, 500)
    }

    private fun releasePlayer() {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
    }

    override fun onDestroy() {
        super.onDestroy()
        releasePlayer()
    }

    private class SongAdapter(
        private val items: List<Song>,
        private val onClick: (Int) -> Unit
    ) : RecyclerView.Adapter<SongAdapter.VH>() {

        class VH(view: View) : RecyclerView.ViewHolder(view) {
            val cover: ImageView = view.findViewById(R.id.itemCover)
            val title: TextView = view.findViewById(R.id.itemTitle)
            val artist: TextView = view.findViewById(R.id.itemArtist)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_song, parent, false)
            return VH(view)
        }

        override fun onBindViewHolder(holder: VH, position: Int) {
            val song = items[position]
            holder.cover.setImageResource(song.coverResId)
            holder.title.text = song.title
            holder.artist.text = song.artist
            holder.itemView.setOnClickListener { onClick(position) }
        }

        override fun getItemCount(): Int = items.size
    }
}
