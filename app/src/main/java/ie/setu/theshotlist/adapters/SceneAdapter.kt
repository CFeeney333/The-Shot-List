package ie.setu.theshotlist.adapters

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso
import ie.setu.theshotlist.R
import ie.setu.theshotlist.databinding.ItemSceneCardBinding
import ie.setu.theshotlist.databinding.ItemSceneListBinding
import ie.setu.theshotlist.models.SceneModel
import java.util.Locale

interface SceneListener {
    fun onSceneClick(scene: SceneModel)
    fun onSceneLongClick(scene: SceneModel)
}

class SceneAdapter(
    private var scenes: List<SceneModel>, 
    private val listener: SceneListener,
    var isListView: Boolean = false
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    var isSelectionMode = false
    val selectedSceneIds = mutableSetOf<Long>()

    companion object {
        const val VIEW_TYPE_LIST = 0
        const val VIEW_TYPE_CARD = 1
    }

    override fun getItemViewType(position: Int): Int {
        return if (isListView) VIEW_TYPE_LIST else VIEW_TYPE_CARD
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == VIEW_TYPE_LIST) {
            val binding = ItemSceneListBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            ListViewHolder(binding)
        } else {
            val binding = ItemSceneCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            CardViewHolder(binding)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val scene = scenes[holder.adapterPosition]
        val isSelected = selectedSceneIds.contains(scene.id)
        if (holder is ListViewHolder) {
            holder.bind(scene, listener, isSelectionMode, isSelected)
        } else if (holder is CardViewHolder) {
            holder.bind(scene, listener, isSelectionMode, isSelected)
        }
    }

    override fun getItemCount(): Int = scenes.size

    fun toggleSelection(sceneId: Long) {
        if (selectedSceneIds.contains(sceneId)) {
            selectedSceneIds.remove(sceneId)
        } else {
            selectedSceneIds.add(sceneId)
        }
        notifyDataSetChanged()
    }

    fun selectAll() {
        if (selectedSceneIds.size == scenes.size) {
            selectedSceneIds.clear()
        } else {
            selectedSceneIds.clear()
            scenes.forEach { selectedSceneIds.add(it.id) }
        }
        notifyDataSetChanged()
    }

    fun clearSelection() {
        isSelectionMode = false
        selectedSceneIds.clear()
        notifyDataSetChanged()
    }

    class ListViewHolder(private val binding: ItemSceneListBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(scene: SceneModel, listener: SceneListener, isSelectionMode: Boolean, isSelected: Boolean) {
            binding.sceneIndex.text = binding.root.context.getString(R.string.label_scene_id, scene.number)
            binding.sceneDescription.text = scene.description
            binding.sceneDescription.visibility = if (scene.description.isEmpty()) View.GONE else View.VISIBLE
            binding.sceneLocation.text = binding.root.context.getString(
                R.string.label_sceneLocation,
                scene.environment.uppercase(Locale.getDefault()),
                scene.location.name.uppercase(Locale.getDefault()),
                scene.timeOfDay.uppercase(Locale.getDefault())
            )

            binding.sceneCheckBox.visibility = if (isSelectionMode) View.VISIBLE else View.GONE
            binding.sceneCheckBox.isChecked = isSelected

            binding.root.setOnClickListener { 
                if (isSelectionMode) listener.onSceneLongClick(scene) else listener.onSceneClick(scene) 
            }
            binding.root.setOnLongClickListener { listener.onSceneLongClick(scene); true }
            binding.sceneCheckBox.setOnClickListener { listener.onSceneLongClick(scene) }
        }
    }

    class CardViewHolder(private val binding: ItemSceneCardBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(scene: SceneModel, listener: SceneListener, isSelectionMode: Boolean, isSelected: Boolean) {
            binding.sceneIndex.text = binding.root.context.getString(R.string.label_scene_id, scene.number)
            binding.sceneDescription.text = scene.description
            binding.sceneDescription.visibility = if (scene.description.isEmpty()) View.GONE else View.VISIBLE
            binding.sceneLocation.text = binding.root.context.getString(
                R.string.label_sceneLocation,
                scene.environment.uppercase(Locale.getDefault()),
                scene.location.name.uppercase(Locale.getDefault()),
                scene.timeOfDay.uppercase(Locale.getDefault())
            )

            if (scene.image != Uri.EMPTY) {
                Picasso.get().load(scene.image)
                    .placeholder(R.drawable.ic_shot_placeholder)
                    .error(R.drawable.ic_shot_placeholder)
                    .into(binding.imageIcon)
            } else {
                binding.imageIcon.setImageResource(R.drawable.ic_shot_placeholder)
            }
            
            binding.sceneCheckBox.visibility = if (isSelectionMode) View.VISIBLE else View.GONE
            binding.sceneCheckBox.isChecked = isSelected

            binding.root.setOnClickListener { 
                if (isSelectionMode) listener.onSceneLongClick(scene) else listener.onSceneClick(scene) 
            }
            binding.root.setOnLongClickListener { listener.onSceneLongClick(scene); true }
            binding.sceneCheckBox.setOnClickListener { listener.onSceneLongClick(scene) }
        }
    }
}
