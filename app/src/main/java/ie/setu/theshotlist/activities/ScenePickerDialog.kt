package ie.setu.theshotlist.activities

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.recyclerview.widget.LinearLayoutManager
import ie.setu.theshotlist.adapters.ScenePickerAdapter
import ie.setu.theshotlist.databinding.DialogScenePickerBinding
import ie.setu.theshotlist.models.ProjectModel

class ScenePickerDialog(
    private val project: ProjectModel,
    private val onItemsSelected: (Map<Long, List<Long>>) -> Unit
) : DialogFragment() {

    private var _binding: DialogScenePickerBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogScenePickerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val alreadyScheduledShotIds = project.scheduledItems
            .flatMap { it.selectedShotIds }
            .toSet()

        val adapter = ScenePickerAdapter(project.scenes, alreadyScheduledShotIds) {
            updateAddButton()
        }

        binding.recyclerView.layoutManager = LinearLayoutManager(context)
        binding.recyclerView.adapter = adapter

        binding.btnCancel.setOnClickListener { dismiss() }
        
        binding.btnAdd.setOnClickListener {
            val selected = mutableMapOf<Long, MutableList<Long>>()
            
            // Group selected shots by scene
            for (shotId in adapter.selectedShotIds) {
                val scene = project.scenes.find { s -> s.shots.any { it.id == shotId } }
                if (scene != null) {
                    selected.getOrPut(scene.id) { mutableListOf() }.add(shotId)
                }
            }
            
            onItemsSelected(selected)
            dismiss()
        }

        updateAddButton()
    }

    private fun updateAddButton() {
        val adapter = binding.recyclerView.adapter as? ScenePickerAdapter
        val count = adapter?.selectedShotIds?.size ?: 0
        binding.btnAdd.isEnabled = count > 0
        binding.btnAdd.text = if (count > 0) "Add $count Shot${if (count > 1) "s" else ""}" else "Add to Schedule"
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState)
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        return dialog
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "ScenePickerDialog"
    }
}
