package com.nicefactory.mp3editorstudio

import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.nicefactory.mp3editorstudio.databinding.ActivityMedia3ExoplayerPlayBinding
import com.nicefactory.mp3editorstudio.media.AudioPlaybackHelper
import com.nicefactory.mp3editorstudio.ui.RecordAdapter
import com.nicefactory.mp3editorstudio.ui.UiRecord

class Media3ExoPlayerPlayActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMedia3ExoplayerPlayBinding
    private var adapter: RecordAdapter? = null
    private var audioHelper: AudioPlaybackHelper? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMedia3ExoplayerPlayBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = RecordAdapter(
            onClick = { item ->
                Snackbar.make(binding.root, item.title, Snackbar.LENGTH_SHORT).show()
            },
            onLongClick = { item ->
                Snackbar.make(binding.root, "Selected: ${item.title}", Snackbar.LENGTH_SHORT).show()
            }
        )
        binding.listToolHistory3.layoutManager = LinearLayoutManager(this)
        binding.listToolHistory3.adapter = adapter

        refreshJoinQueue()

        audioHelper = AudioPlaybackHelper(this)

        binding.toolSummaryCard3.setOnClickListener {
            val uri = MainActivity.lastSelectedFileUri
            if (uri == null) {
                Snackbar.make(binding.root, "Select an audio file first.", Snackbar.LENGTH_LONG).show()
            } else {
                audioHelper?.playUri(uri)
            }
        }

        binding.btnRunTool3.setOnClickListener {
            val uri = MainActivity.lastSelectedFileUri
            if (uri == null) {
                Snackbar.make(binding.root, "Select an audio file first.", Snackbar.LENGTH_LONG).show()
            } else {
                audioHelper?.playUri(uri)
            }
        }
    }
    private fun refreshJoinQueue() {
        val rows = MainActivity.selectedAudioQueue.mapIndexed { idx, item ->
            UiRecord(idx.toLong() + 1L, item.name, item.meta, item.uri.toString())
        }
        adapter?.submitList(rows)
    }
    override fun onResume() {
        super.onResume()
        refreshJoinQueue()
    }

    override fun onDestroy() {
        audioHelper?.release()
        audioHelper = null
        super.onDestroy()
    }
}
