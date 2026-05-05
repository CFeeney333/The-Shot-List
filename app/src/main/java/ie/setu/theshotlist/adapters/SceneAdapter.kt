package ie.setu.theshotlist.adapters

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso
import ie.setu.theshotlist.R
import ie.setu.theshotlist.databinding.CardSceneBinding
import ie.setu.theshotlist.models.SceneModel
import java.util.Collections
import java.util.Locale

interface SceneListener {
    fun onSceneClick(scene: SceneModel)
    fun onSceneLongClick(scene: SceneModel)
    fun onStartDrag(viewHolder: RecyclerView.ViewHolder)
}

class SceneAdapter(private var scenes: List<SceneModel>, private val listener: SceneListener) :
    RecyclerView.Adapter<SceneAdapter.MainHolder>() {

    var isSelectionMode = false
    val selectedSceneIds = mutableSetOf<Long>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MainHolder {
        val binding = CardSceneBinding
            .inflate(LayoutInflater.from(parent.context), parent, false)
        return MainHolder(binding)
    }

    override fun onBindViewHolder(holder: MainHolder, position: Int) {
        val scene = scenes[holder.adapterPosition]
        holder.bind(scene, listener, isSelectionMode, selectedSceneIds.contains(scene.id))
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

    fun onItemMove(fromPosition: Int, toPosition: Int): Boolean {
        if (fromPosition < toPosition) {
            for (i in fromPosition until toPosition) {
                Collections.swap(scenes, i, i + 1)
            }
        } else {
            for (i in fromPosition downTo toPosition + 1) {
                Collections.swap(scenes, i, i - 1)
            }
        }
        notifyItemMoved(fromPosition, toPosition)
        return true
    }

    class MainHolder(private val binding: CardSceneBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(scene: SceneModel, listener: SceneListener, isSelectionMode: Boolean, isSelected: Boolean) {
            binding.sceneIndex.text = String.format(Locale.US, "%02d", scene.number)
            binding.sceneDescription.text = scene.description
            binding.sceneDescription.visibility = if (scene.description.isEmpty()) View.GONE else View.VISIBLE
            binding.sceneLocation.text = binding.root.context.getString(
                R.string.label_sceneLocation,
                scene.environment.uppercase(Locale.getDefault()),
                scene.location.name.uppercase(Locale.getDefault()),
                scene.timeOfDay.uppercase(Locale.getDefault())
            )

            if (scene.image != Uri.EMPTY) {
                Picasso.get()
                    .load(scene.image)
                    .placeholder(R.drawable.ic_shot_placeholder)
                    .error(R.drawable.ic_shot_placeholder)
                    .into(binding.imageIcon)
            } else {
                binding.imageIcon.setImageResource(R.drawable.ic_shot_placeholder)
            }
            
            binding.sceneCheckBox.visibility = if (isSelectionMode) View.VISIBLE else View.GONE
            binding.sceneCheckBox.isChecked = isSelected

            binding.root.setOnClickListener { 
                if (isSelectionMode) {
                    listener.onSceneLongClick(scene)
                } else {
                    listener.onSceneClick(scene) 
                }
            }

            binding.root.setOnLongClickListener {
                listener.onSceneLongClick(scene)
                true
            }

            binding.sceneCheckBox.setOnClickListener {
                listener.onSceneLongClick(scene)
            }

            binding.dragHandle.setOnTouchListener { v, event ->
                if (event.actionMasked == android.view.MotionEvent.ACTION_DOWN) {
                    listener.onStartDrag(this)
                }
                v.performClick()
                false
            }
        }
    }
}
