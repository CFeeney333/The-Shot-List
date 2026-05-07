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
    private val items: MutableList<ScheduleItemModel>,
    private val listener: DailyScheduleListener
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val displayItems = mutableListOf<DisplayItem>()
    private val collapsedHeaderIds = mutableSetOf<Long>()

    init {
        updateDisplayItems()
    }

    sealed class DisplayItem {
        data class SceneHeader(
            val id: Long, // ID of the first shot in this block to uniquely identify the header
            val sceneId: Long, 
            val sceneNumber: Int, 
            val locationName: String, 
            val shotCount: Int,
            val isContinuation: Boolean = false,
            val isExpanded: Boolean = true
        ) : DisplayItem()
        data class Shot(val shot: ShotModel, val sceneNumber: Int, val originalId: Long) : DisplayItem()
        data class Break(val item: ScheduleItemModel) : DisplayItem()
    }

    private fun updateDisplayItems() {
        displayItems.clear()
        val sceneOccurrences = mutableMapOf<Long, Int>()
        
        var currentSceneId: Long? = null
        var currentSceneShotCount = 0
        var headerIndex = -1

        for (i in items.indices) {
            val item = items[i]
            
            if (item.type == ScheduleItemType.SCENE) {
                if (item.sceneId != currentSceneId) {
                    currentSceneId = item.sceneId
                    val scene = project.scenes.find { it.id == item.sceneId }
                    
                    val count = sceneOccurrences.getOrDefault(item.sceneId!!, 0)
                    sceneOccurrences[item.sceneId!!] = count + 1
                    
                    val isExpanded = !collapsedHeaderIds.contains(item.id)
                    
                    displayItems.add(DisplayItem.SceneHeader(
                        id = item.id,
                        sceneId = item.sceneId!!,
                        sceneNumber = scene?.number ?: 0,
                        locationName = scene?.location?.name ?: "Unknown",
                        shotCount = 0,
                        isContinuation = count > 0,
                        isExpanded = isExpanded
                    ))
                    headerIndex = displayItems.size - 1
                    currentSceneShotCount = 0
                }

                val scene = project.scenes.find { it.id == item.sceneId }
                val shot = scene?.shots?.find { it.id == item.shotId }
                if (shot != null) {
                    val isExpanded = (displayItems[headerIndex] as DisplayItem.SceneHeader).isExpanded
                    if (isExpanded) {
                        displayItems.add(DisplayItem.Shot(shot, scene.number, item.id))
                    }
                    currentSceneShotCount++
                    
                    val header = displayItems[headerIndex] as DisplayItem.SceneHeader
                    displayItems[headerIndex] = header.copy(shotCount = currentSceneShotCount)
                }
            } else {
                displayItems.add(DisplayItem.Break(item))
                currentSceneId = null
            }
        }
    }

    fun onItemMove(fromPosition: Int, toPosition: Int): Boolean {
        val fromItem = displayItems[fromPosition]
        val toItem = displayItems[toPosition]

        // 1. Identify the items to move
        val itemsToMove = mutableListOf<ScheduleItemModel>()
        if (fromItem is DisplayItem.SceneHeader) {
            // Find all items in the original list that belong to this block
            val startIndex = items.indexOfFirst { it.id == fromItem.id }
            if (startIndex == -1) return false
            
            itemsToMove.add(items[startIndex])
            for (i in startIndex + 1 until items.size) {
                if (items[i].type == ScheduleItemType.SCENE && items[i].sceneId == fromItem.sceneId) {
                    itemsToMove.add(items[i])
                } else {
                    break
                }
            }
        } else {
            val fromRealId = when(fromItem) {
                is DisplayItem.Shot -> fromItem.originalId
                is DisplayItem.Break -> fromItem.item.id
                else -> return false
            }
            val originalIndex = items.indexOfFirst { it.id == fromRealId }
            if (originalIndex != -1) itemsToMove.add(items[originalIndex])
        }

        if (itemsToMove.isEmpty()) return false

        // 2. Identify where they should land
        val toRealId = when(toItem) {
            is DisplayItem.Shot -> toItem.originalId
            is DisplayItem.Break -> toItem.item.id
            is DisplayItem.SceneHeader -> toItem.id
        }

        var toIndex = items.indexOfFirst { it.id == toRealId }
        if (toIndex == -1) return false

        // Adjustment: if moving down, the target index shifts
        // val fromIndex = items.indexOfFirst { it.id == itemsToMove.first().id }
        
        // Remove items
        items.removeAll(itemsToMove)
        
        // Find new toIndex after removal
        toIndex = items.indexOfFirst { it.id == toRealId }
        
        // If we dropped onto an item, decide if we go before or after
        if (toPosition > fromPosition) toIndex++ 
        
        if (toIndex < 0) toIndex = 0
        if (toIndex > items.size) toIndex = items.size

        items.addAll(toIndex, itemsToMove)
        
        updateDisplayItems()
        notifyDataSetChanged()
        return true
    }

    fun toggleHeader(headerId: Long) {
        if (collapsedHeaderIds.contains(headerId)) {
            collapsedHeaderIds.remove(headerId)
        } else {
            collapsedHeaderIds.add(headerId)
        }
        updateDisplayItems()
        notifyDataSetChanged()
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
            is SceneViewHolder -> holder.bind((item as DisplayItem.SceneHeader), this)
            is ShotViewHolder -> holder.bind((item as DisplayItem.Shot), listener)
            is BreakViewHolder -> holder.bind((item as DisplayItem.Break).item)
        }
    }

    override fun getItemCount(): Int = displayItems.size

    class SceneViewHolder(val binding: ItemShootDaySceneBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: DisplayItem.SceneHeader, adapter: DailyScheduleAdapter) {
            val title = "SCENE ${item.sceneNumber}${if (item.isContinuation) " (CONT.)" else ""}"
            binding.sceneTitle.text = title
            binding.sceneSubtitle.text = "${item.locationName.uppercase()} | ${item.shotCount} SHOTS"
            
            binding.expandIcon.visibility = View.VISIBLE
            binding.expandIcon.rotation = if (item.isExpanded) 180f else 0f
            
            binding.root.setOnClickListener { adapter.toggleHeader(item.id) }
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
