package ie.setu.theshotlist.adapters

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import ie.setu.theshotlist.R
import ie.setu.theshotlist.databinding.ItemPickerSceneBinding
import ie.setu.theshotlist.databinding.ItemPickerShotBinding
import ie.setu.theshotlist.helpers.getShotDisplayName
import ie.setu.theshotlist.models.SceneModel
import ie.setu.theshotlist.models.ShotModel

class ScenePickerAdapter(
    private val allScenes: List<SceneModel>,
    private val alreadyScheduledShotIds: Set<Long>,
    val onSelectionChanged: () -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val expandedSceneIds = mutableSetOf<Long>()
    val selectedShotIds = mutableSetOf<Long>()
    
    private var displayItems = mutableListOf<PickerItem>()

    sealed class PickerItem {
        data class SceneHeader(val scene: SceneModel) : PickerItem()
        data class Shot(val shot: ShotModel, val sceneId: Long, val sceneNumber: Int, val isScheduled: Boolean) : PickerItem()
    }

    init {
        updateDisplayItems()
    }

    private fun updateDisplayItems() {
        displayItems.clear()
        for (scene in allScenes) {
            displayItems.add(PickerItem.SceneHeader(scene))
            if (expandedSceneIds.contains(scene.id)) {
                for (shot in scene.shots) {
                    displayItems.add(PickerItem.Shot(shot, scene.id, scene.number, alreadyScheduledShotIds.contains(shot.id)))
                }
            }
        }
    }

    override fun getItemViewType(position: Int): Int = when (displayItems[position]) {
        is PickerItem.SceneHeader -> 0
        is PickerItem.Shot -> 1
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == 0) {
            SceneViewHolder(ItemPickerSceneBinding.inflate(inflater, parent, false))
        } else {
            ShotViewHolder(ItemPickerShotBinding.inflate(inflater, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = displayItems[position]
        if (holder is SceneViewHolder) {
            holder.bind(item as PickerItem.SceneHeader)
        } else if (holder is ShotViewHolder) {
            holder.bind(item as PickerItem.Shot)
        }
    }

    override fun getItemCount(): Int = displayItems.size

    inner class SceneViewHolder(val binding: ItemPickerSceneBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: PickerItem.SceneHeader) {
            binding.sceneTitle.text = "Scene ${item.scene.number}"
            binding.sceneSubtitle.text = "${item.scene.location.name} | ${item.scene.shots.size} Shots"
            binding.expandIcon.rotation = if (expandedSceneIds.contains(item.scene.id)) 180f else 0f
            
            // Selection logic
            val sceneShots = item.scene.shots
            val availableShots = sceneShots.filter { !alreadyScheduledShotIds.contains(it.id) }
            val selectedInScene = availableShots.filter { selectedShotIds.contains(it.id) }
            
            when {
                availableShots.isEmpty() -> {
                    binding.sceneCheckboxImage.setImageResource(R.drawable.ic_check_box)
                    binding.sceneCheckboxImage.alpha = 0.5f
                    binding.sceneCheckboxImage.isEnabled = false
                }
                selectedInScene.isEmpty() -> {
                    binding.sceneCheckboxImage.setImageResource(R.drawable.ic_check_box_blank)
                    binding.sceneCheckboxImage.alpha = 1.0f
                    binding.sceneCheckboxImage.isEnabled = true
                }
                selectedInScene.size == availableShots.size -> {
                    binding.sceneCheckboxImage.setImageResource(R.drawable.ic_check_box)
                    binding.sceneCheckboxImage.alpha = 1.0f
                    binding.sceneCheckboxImage.isEnabled = true
                }
                else -> {
                    binding.sceneCheckboxImage.setImageResource(R.drawable.ic_indeterminate)
                    binding.sceneCheckboxImage.alpha = 1.0f
                    binding.sceneCheckboxImage.isEnabled = true
                }
            }

            binding.sceneCheckboxImage.setOnClickListener {
                val currentlyAllSelected = selectedInScene.size == availableShots.size
                
                if (currentlyAllSelected) {
                    availableShots.forEach { shot -> selectedShotIds.remove(shot.id) }
                } else {
                    availableShots.forEach { shot -> selectedShotIds.add(shot.id) }
                }
                notifyDataSetChanged()
                onSelectionChanged()
            }

            binding.root.setOnClickListener {
                if (expandedSceneIds.contains(item.scene.id)) {
                    expandedSceneIds.remove(item.scene.id)
                } else {
                    expandedSceneIds.add(item.scene.id)
                }
                updateDisplayItems()
                notifyDataSetChanged()
            }
        }
    }

    inner class ShotViewHolder(val binding: ItemPickerShotBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: PickerItem.Shot) {
            val context = binding.root.context
            val displayName = getShotDisplayName(item.shot.name)
            binding.shotTitle.text = context.getString(R.string.label_shot_id, item.sceneNumber, displayName) + " - ${item.shot.size}"
            
            binding.shotCheckbox.setOnCheckedChangeListener(null)
            
            if (item.shot.isFilmed) {
                binding.shotCheckbox.isChecked = true
                binding.shotCheckbox.isEnabled = false
                binding.scheduledBadge.text = context.getString(R.string.label_filmed)
                
                val successColor = ContextCompat.getColor(context, R.color.success_primary)
                binding.scheduledBadge.backgroundTintList = ColorStateList.valueOf(successColor)
                binding.scheduledBadge.setTextColor(ContextCompat.getColor(context, R.color.white))
                
                binding.scheduledBadge.visibility = android.view.View.VISIBLE
                binding.root.alpha = 0.5f
                binding.root.setOnClickListener(null)
            } else if (item.isScheduled) {
                binding.shotCheckbox.isChecked = true
                binding.shotCheckbox.isEnabled = false
                binding.scheduledBadge.text = context.getString(R.string.label_scheduled)
                
                val errorColor = ContextCompat.getColor(context, R.color.studio_error)
                binding.scheduledBadge.backgroundTintList = ColorStateList.valueOf(errorColor)
                binding.scheduledBadge.setTextColor(ContextCompat.getColor(context, R.color.white))
                
                binding.scheduledBadge.visibility = android.view.View.VISIBLE
                binding.root.alpha = 0.5f
                binding.root.setOnClickListener(null)
            }
else {
                binding.shotCheckbox.isChecked = selectedShotIds.contains(item.shot.id)
                binding.shotCheckbox.isEnabled = true
                binding.scheduledBadge.visibility = android.view.View.GONE
                binding.root.alpha = 1.0f
                binding.root.setOnClickListener {
                    binding.shotCheckbox.isChecked = !binding.shotCheckbox.isChecked
                }
            }

            binding.shotCheckbox.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) {
                    selectedShotIds.add(item.shot.id)
                } else {
                    selectedShotIds.remove(item.shot.id)
                }
                notifyDataSetChanged()
                onSelectionChanged()
            }
        }
    }
}
