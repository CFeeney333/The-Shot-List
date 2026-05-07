package ie.setu.theshotlist.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ie.setu.theshotlist.R
import ie.setu.theshotlist.databinding.ItemShootDayBreakBinding
import ie.setu.theshotlist.databinding.ItemShootDaySceneBinding
import ie.setu.theshotlist.databinding.ItemShootDayShotBinding
import ie.setu.theshotlist.models.ProjectModel
import ie.setu.theshotlist.models.ScheduleItemModel
import ie.setu.theshotlist.models.ScheduleItemType
import ie.setu.theshotlist.models.ShotModel

interface DailyScheduleListener {
    fun onSceneClick(item: ScheduleItemModel)
    fun onShotToggle(shotId: Long, isDone: Boolean)
}

class DailyScheduleAdapter(
    private val project: ProjectModel,
    private val items: List<ScheduleItemModel>,
    private val listener: DailyScheduleListener
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val displayItems = mutableListOf<DisplayItem>()

    init {
        updateDisplayItems()
    }

    sealed class DisplayItem {
        data class SceneHeader(
            val sceneId: Long, 
            val sceneNumber: Int, 
            val locationName: String, 
            val shotCount: Int,
            val isContinuation: Boolean = false
        ) : DisplayItem()
        data class Shot(val shot: ShotModel, val sceneNumber: Int) : DisplayItem()
        data class Break(val item: ScheduleItemModel) : DisplayItem()
    }

    private fun updateDisplayItems() {
        displayItems.clear()
        val sceneOccurrences = mutableMapOf<Long, Int>() // To track (CONT.)
        
        var currentSceneId: Long? = null
        var currentSceneShotCount = 0
        var headerIndex = -1

        for (i in items.indices) {
            val item = items[i]
            
            if (item.type == ScheduleItemType.SCENE) {
                // If the scene changed or we hit a break/different type previously
                if (item.sceneId != currentSceneId) {
                    currentSceneId = item.sceneId
                    val scene = project.scenes.find { it.id == item.sceneId }
                    
                    val count = sceneOccurrences.getOrDefault(item.sceneId!!, 0)
                    sceneOccurrences[item.sceneId!!] = count + 1
                    
                    displayItems.add(DisplayItem.SceneHeader(
                        sceneId = item.sceneId!!,
                        sceneNumber = scene?.number ?: 0,
                        locationName = scene?.location?.name ?: "Unknown",
                        shotCount = 0, // Will update this
                        isContinuation = count > 0
                    ))
                    headerIndex = displayItems.size - 1
                    currentSceneShotCount = 0
                }

                // Add the shot
                val scene = project.scenes.find { it.id == item.sceneId }
                val shot = scene?.shots?.find { it.id == item.shotId }
                if (shot != null) {
                    displayItems.add(DisplayItem.Shot(shot, scene.number))
                    currentSceneShotCount++
                    
                    // Update the header's shot count
                    val header = displayItems[headerIndex] as DisplayItem.SceneHeader
                    displayItems[headerIndex] = header.copy(shotCount = currentSceneShotCount)
                }
            } else {
                // It's a break
                displayItems.add(DisplayItem.Break(item))
                currentSceneId = null // Reset grouping on breaks
            }
        }
    }

    fun refresh() {
        updateDisplayItems()
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int = when (displayItems[position]) {
        is DisplayItem.SceneHeader -> 0
        is DisplayItem.Shot -> 1
        is DisplayItem.Break -> 2
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            0 -> SceneViewHolder(ItemShootDaySceneBinding.inflate(inflater, parent, false))
            1 -> ShotViewHolder(ItemShootDayShotBinding.inflate(inflater, parent, false))
            else -> BreakViewHolder(ItemShootDayBreakBinding.inflate(inflater, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = displayItems[position]
        when (holder) {
            is SceneViewHolder -> holder.bind((item as DisplayItem.SceneHeader), listener)
            is ShotViewHolder -> holder.bind((item as DisplayItem.Shot), listener)
            is BreakViewHolder -> holder.bind((item as DisplayItem.Break).item)
        }
    }

    override fun getItemCount(): Int = displayItems.size

    class SceneViewHolder(val binding: ItemShootDaySceneBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: DisplayItem.SceneHeader, listener: DailyScheduleListener) {
            val title = "SCENE ${item.sceneNumber}${if (item.isContinuation) " (CONT.)" else ""}"
            binding.sceneTitle.text = title
            binding.sceneSubtitle.text = "${item.locationName.uppercase()} | ${item.shotCount} SHOTS"
            
            // Expansion logic removed for now as requested or until re-implemented for flat list
            binding.expandIcon.visibility = android.view.View.GONE
        }
    }

    class ShotViewHolder(val binding: ItemShootDayShotBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: DisplayItem.Shot, listener: DailyScheduleListener) {
            binding.shotTitle.text = "${item.sceneNumber}${item.shot.name} - ${item.shot.size}"
            // Logic for completion will be added later as requested
        }
    }

    class BreakViewHolder(val binding: ItemShootDayBreakBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ScheduleItemModel) {
            val context = binding.root.context
            binding.breakTitle.text = context.getString(R.string.label_break_format, item.title.uppercase(), item.durationMinutes)
        }
    }
}
