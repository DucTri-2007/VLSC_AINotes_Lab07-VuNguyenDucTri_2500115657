package vn.edu.vlsc.lab7.ui

import android.os.Bundle
import androidx.activity.viewModels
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
    private var editingNote: NoteEntity? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = NoteAdapter(
            onEditClick = { note ->
                editingNote = note
                binding.edtTitle.setText(note.title)
                binding.edtContent.setText(note.content)
                binding.btnSave.text = "Cập nhật Note"
                binding.edtTitle.requestFocus()
            },
            onDeleteClick = { note ->
                if (editingNote?.id == note.id) {
                    editingNote = null
                    binding.btnSave.text = "Lưu Note"
                    binding.edtTitle.text?.clear()
                    binding.edtContent.text?.clear()
                }
                viewModel.deleteNote(note)
            }
        )

        binding.recyclerNotes.layoutManager = LinearLayoutManager(this)
        binding.recyclerNotes.adapter = adapter

        binding.btnSave.setOnClickListener {
            val title = binding.edtTitle.text.toString()
            val content = binding.edtContent.text.toString()
            if (title.isNotBlank() && content.isNotBlank()) {
                val currentEditing = editingNote
                if (currentEditing != null) {
                    viewModel.updateNote(
                        currentEditing.copy(
                            title = title,
                            content = content,
                            timestamp = System.currentTimeMillis()
                        )
                    )
                    editingNote = null
                    binding.btnSave.text = "Lưu Note"
                } else {
                    viewModel.addNote(title, content)
                }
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
}
