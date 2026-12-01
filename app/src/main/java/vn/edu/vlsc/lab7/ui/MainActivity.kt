package vn.edu.vlsc.lab7.ui

import android.os.Bundle
import android.widget.EditText
import android.widget.LinearLayout
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import kotlinx.coroutines.launch
import vn.edu.vlsc.lab7.data.local.NoteEntity
import vn.edu.vlsc.lab7.databinding.ActivityMainBinding
import vn.edu.vlsc.lab7.viewmodel.NoteViewModel

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val viewModel: NoteViewModel by viewModels()
    private lateinit var adapter: NoteAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = NoteAdapter(
            onEditClick = { note -> showEditDialog(note) },
            onDeleteClick = { note -> viewModel.deleteNote(note) }
        )

        binding.recyclerNotes.layoutManager = LinearLayoutManager(this)
        binding.recyclerNotes.adapter = adapter

        binding.btnSave.setOnClickListener {
            val title = binding.edtTitle.text.toString()
            val content = binding.edtContent.text.toString()
            if (title.isNotBlank() && content.isNotBlank()) {
                viewModel.addNote(title, content)
                binding.edtTitle.text?.clear()
                binding.edtContent.text?.clear()
            }
        }

        // Lắng nghe dữ liệu realtime từ Room DB qua StateFlow
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.notesFlow.collect { notes ->
                    adapter.submitList(notes)
                    binding.tvStatus.text = "Tổng số Note: ${notes.size}"
                }
            }
        }
    }

    private fun showEditDialog(note: NoteEntity) {
        val edtTitle = EditText(this).apply {
            hint = "Tiêu đề"
            setText(note.title)
        }
        val edtContent = EditText(this).apply {
            hint = "Nội dung"
            setText(note.content)
        }
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val pad = (16 * resources.displayMetrics.density).toInt()
            setPadding(pad, pad / 2, pad, 0)
            addView(edtTitle)
            addView(edtContent)
        }

        AlertDialog.Builder(this)
            .setTitle("Sửa Note")
            .setView(container)
            .setPositiveButton("Lưu") { _, _ ->
                val newTitle = edtTitle.text.toString()
                val newContent = edtContent.text.toString()
                if (newTitle.isNotBlank() && newContent.isNotBlank()) {
                    viewModel.updateNote(
                        note.copy(
                            title = newTitle,
                            content = newContent,
                            timestamp = System.currentTimeMillis()
                        )
                    )
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }
}
