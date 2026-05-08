package ie.setu.theshotlist.adapters

import android.graphics.Paint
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
import ie.setu.theshotlist.helpers.getShotDisplayName
import android.util.TypedValue

interface DailyScheduleListener {
    fun onSceneClick(item: ScheduleItemModel)
    fun onShotClick(item: ScheduleItemModel)
    fun onBreakClick(item: ScheduleItemModel)
    fun onShotToggle(shotId: Long, isDone: Boolean)
    fun onItemLongClick(item: ScheduleItemModel, isBlock: Boolean = false)
    fun onStartDrag(viewHolder: RecyclerView.ViewHolder)
}

class DailyScheduleAdapter(
    private var project: ProjectModel,
    private val items: MutableList<ScheduleItemModel>,
    private val callTime: String,
    private val listener: DailyScheduleListener,
    private val isBacklog: Boolean = false
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val displayItems = mutableListOf<DisplayItem>()
    private val expandedHeaderIds = mutableSetOf<Long>()
    private var isDragging = false
    private var draggedItemId: Long? = null
    
    var isSelectionMode = false
    val selectedItemIds = mutableSetOf<Long>()

    init {
        setHasStableIds(true)
        updateDisplayItems()
    }

    override fun getItemId(position: Int): Long {
        return when (val item = displayItems[position]) {
            is DisplayItem.SceneHeader -> item.id
            is DisplayItem.Shot -> item.item.id
            is DisplayItem.Break -> item.item.id
            is DisplayItem.Note -> item.item.id
        }
    }
    
    fun onDragStart(id: Long?) {
        isDragging = true
        draggedItemId = id
    }

    fun onDragEnd() {
        isDragging = false
        draggedItemId = null
        updateDisplayItems()
        notifyDataSetChanged()
    }
    
    fun onHoverHeader(position: Int) {
        // Removed automatic expansion on hover to prevent crashes during drag
    }

    sealed class DisplayItem {
        data class SceneHeader(
            val id: Long, // ID of the first shot in this block to uniquely identify the header
            val sceneId: Long, 
            val sceneNumber: Int, 
            val locationName: String, 
            val shotCount: Int,
            val totalDuration: Int = 0,
            val startTime: String = "",
            val isContinuation: Boolean = false,
            val isExpanded: Boolean = true,
            val hasWarning: Boolean = false
        ) : DisplayItem()
        data class Shot(
            val item: ScheduleItemModel,
            val shot: ShotModel, 
            val sceneNumber: Int,
            val startTime: String = ""
        ) : DisplayItem()
        data class Break(val item: ScheduleItemModel, val startTime: String = "") : DisplayItem()
        data class Note(val item: ScheduleItemModel, val startTime: String = "") : DisplayItem()
    }

    private fun updateDisplayItems() {
        displayItems.clear()
        val sceneOccurrences = mutableMapOf<Long, Int>()
        
        var currentSceneId: Long? = null
        var currentSceneShotCount = 0
        var currentSceneDuration = 0
        var headerIndex = -1
        
        var currentTime = callTime

        for (i in items.indices) {
            val item = items[i]
            
            if (item.type == ScheduleItemType.SCENE) {
                if (item.sceneId != currentSceneId) {
                    currentSceneId = item.sceneId
                    val scene = project.scenes.find { it.id == item.sceneId }
                    
                    val count = sceneOccurrences.getOrDefault(item.sceneId!!, 0)
                    sceneOccurrences[item.sceneId!!] = count + 1
                    
                    // A header is expanded if it's in expanded list, OR if it's being dragged
                    var isExpanded = expandedHeaderIds.contains(item.id) || draggedItemId == item.id
                    
                    // NEW: Support expansion inheritance when moving shots to the head of a block
                    if (!isExpanded) {
                        var j = i + 1
                        while (j < items.size && items[j].type == ScheduleItemType.SCENE && items[j].sceneId == currentSceneId) {
                            if (expandedHeaderIds.contains(items[j].id)) {
                                isExpanded = true
                                expandedHeaderIds.add(item.id)
                                break
                            }
                            j++
                        }
                    }
                    
                    displayItems.add(DisplayItem.SceneHeader(
                        id = item.id,
                        sceneId = item.sceneId!!,
                        sceneNumber = scene?.number ?: 0,
                        locationName = scene?.location?.name ?: "Unknown",
                        shotCount = 0,
                        totalDuration = 0,
                        startTime = currentTime,
                        isContinuation = count > 0,
                        isExpanded = isExpanded
                    ))
                    headerIndex = displayItems.size - 1
                    currentSceneShotCount = 0
                    currentSceneDuration = 0
                }

                val scene = project.scenes.find { it.id == item.sceneId }
                val shot = scene?.shots?.find { it.id == item.shotId }
                if (shot != null) {
                    val header = (displayItems[headerIndex] as DisplayItem.SceneHeader)
                    // Shot is visible if header is expanded OR if the shot itself is being dragged
                    if (header.isExpanded || draggedItemId == item.id) {
                        displayItems.add(DisplayItem.Shot(item, shot, scene.number, currentTime))
                    }
                    currentSceneShotCount++
                    currentSceneDuration += item.durationMinutes
                    
                    val hasWarning = header.hasWarning || item.durationMinutes <= 0
                    
                    displayItems[headerIndex] = header.copy(
                        shotCount = currentSceneShotCount,
                        totalDuration = currentSceneDuration,
                        hasWarning = hasWarning
                    )
                    currentTime = addMinutesToTime(currentTime, item.durationMinutes)
                }
            } else if (item.type == ScheduleItemType.BREAK) {
                displayItems.add(DisplayItem.Break(item, currentTime))
                currentTime = addMinutesToTime(currentTime, item.durationMinutes)
                currentSceneId = null
            } else if (item.type == ScheduleItemType.NOTE) {
                displayItems.add(DisplayItem.Note(item, currentTime))
                currentSceneId = null
            }
        }
    }

    private fun addMinutesToTime(time: String, minutes: Int): String {
        try {
            val parts = time.split(":")
            if (parts.size != 2) return time
            var h = parts[0].toInt()
            var m = parts[1].toInt()
            
            m += minutes
            h += m / 60
            m %= 60
            h %= 24
            
            return String.format(java.util.Locale.getDefault(), "%02d:%02d", h, m)
        } catch (e: Exception) {
            return time
        }
    }

    fun onItemMove(fromPosition: Int, toPosition: Int): Boolean {
        val fromItem = displayItems.getOrNull(fromPosition) ?: return false
        val toItem = displayItems.getOrNull(toPosition) ?: return false

        // 1. Identify items to move in 'items' (the source of truth)
        val itemsToMove = mutableListOf<ScheduleItemModel>()
        if (fromItem is DisplayItem.SceneHeader) {
            val startIndex = items.indexOfFirst { it.id == fromItem.id }
            if (startIndex != -1) {
                val sceneId = fromItem.sceneId
                itemsToMove.add(items[startIndex])
                // Add all subsequent shots of the same scene block
                for (i in startIndex + 1 until items.size) {
                    if (items[i].type == ScheduleItemType.SCENE && items[i].sceneId == sceneId) {
                        itemsToMove.add(items[i])
                    } else break
                }
            }
        } else {
            val fromRealId = when (fromItem) {
                is DisplayItem.Shot -> fromItem.item.id
                is DisplayItem.Break -> fromItem.item.id
                is DisplayItem.Note -> fromItem.item.id
                else -> -1L
            }
            val idx = items.indexOfFirst { it.id == fromRealId }
            if (idx != -1) itemsToMove.add(items[idx])
        }

        if (itemsToMove.isEmpty()) return false

        // 2. Identify target position in 'items'
        val toRealId = when (toItem) {
            is DisplayItem.Shot -> toItem.item.id
            is DisplayItem.Break -> toItem.item.id
            is DisplayItem.Note -> toItem.item.id
            is DisplayItem.SceneHeader -> toItem.id
        }

        // Check if we're moving outside our own block
        val isInternalMove = itemsToMove.any { it.id == toRealId }
        
        if (!isInternalMove) {
            var toIndex = items.indexOfFirst { it.id == toRealId }
            if (toIndex != -1) {
                items.removeAll(itemsToMove)
                // Re-find toIndex after removal
                toIndex = items.indexOfFirst { it.id == toRealId }
                
                if (toPosition > fromPosition) {
                    // If moving down onto a header, move past its whole block
                    if (toItem is DisplayItem.SceneHeader) {
                        while (toIndex + 1 < items.size && 
                               items[toIndex + 1].type == ScheduleItemType.SCENE && 
                               items[toIndex + 1].sceneId == toItem.sceneId) {
                            toIndex++
                        }
                    }
                    toIndex++
                }
                
                if (toIndex < 0) toIndex = 0
                if (toIndex > items.size) toIndex = items.size
                items.addAll(toIndex, itemsToMove)
            }
        }

        // 3. Update displayItems manually to keep size constant and animation smooth
        val movingDisplayItem = displayItems.removeAt(fromPosition)
        displayItems.add(toPosition, movingDisplayItem)

        // 4. Notify RecyclerView of the move
        notifyItemMoved(fromPosition, toPosition)
        return true
    }

    fun toggleHeader(headerId: Long) {
        if (expandedHeaderIds.contains(headerId)) {
            expandedHeaderIds.remove(headerId)
        } else {
            expandedHeaderIds.add(headerId)
        }
        // Force a fresh lookup of shots in case project state changed
        updateDisplayItems()
        notifyDataSetChanged()
    }

    fun toggleSelection(itemId: Long) {
        if (selectedItemIds.contains(itemId)) {
            selectedItemIds.remove(itemId)
        } else {
            selectedItemIds.add(itemId)
        }
        
        // Ensure selection mode stays on if we just selected something
        if (selectedItemIds.isNotEmpty()) isSelectionMode = true
        
        notifyDataSetChanged()
    }

    fun toggleBlockSelection(headerId: Long) {
        val header = displayItems.find { it is DisplayItem.SceneHeader && it.id == headerId } as? DisplayItem.SceneHeader ?: return
        val block = getBlockItems(header)
        val allSelected = block.all { selectedItemIds.contains(it.id) }
        
        block.forEach {
            if (allSelected) selectedItemIds.remove(it.id)
            else selectedItemIds.add(it.id)
        }
        
        // Ensure selection mode stays on if we just selected something
        if (selectedItemIds.isNotEmpty()) isSelectionMode = true

        notifyDataSetChanged()
    }

    fun selectAll() {
        if (selectedItemIds.size == items.size) {
            selectedItemIds.clear()
        } else {
            selectedItemIds.clear()
            items.forEach { selectedItemIds.add(it.id) }
        }
        notifyDataSetChanged()
    }

    fun clearSelection() {
        isSelectionMode = false
        selectedItemIds.clear()
        notifyDataSetChanged()
    }

    fun expandAll() {
        val allHeaderIds = items.filter { it.type == ScheduleItemType.SCENE }.map { it.id }
        expandedHeaderIds.clear()
        expandedHeaderIds.addAll(allHeaderIds)
        updateDisplayItems()
        notifyDataSetChanged()
    }

    fun collapseAll() {
        expandedHeaderIds.clear()
        updateDisplayItems()
        notifyDataSetChanged()
    }

    fun isAllExpanded(): Boolean {
        val allHeaderIds = items.filter { it.type == ScheduleItemType.SCENE }.map { it.id }
        return allHeaderIds.isNotEmpty() && expandedHeaderIds.containsAll(allHeaderIds)
    }

    fun refresh(newProject: ProjectModel? = null) {
        if (newProject != null) {
            this.project = newProject
        }
        updateDisplayItems()
        notifyDataSetChanged()
    }

    fun setItems(newItems: List<ScheduleItemModel>) {
        items.clear()
        items.addAll(newItems)
        updateDisplayItems()
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int = when (displayItems[position]) {
        is DisplayItem.SceneHeader -> 0
        is DisplayItem.Shot -> 1
        is DisplayItem.Break -> 2
        is DisplayItem.Note -> 3
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            0 -> SceneViewHolder(ItemShootDaySceneBinding.inflate(inflater, parent, false))
            1 -> ShotViewHolder(ItemShootDayShotBinding.inflate(inflater, parent, false))
            2 -> BreakViewHolder(ItemShootDayBreakBinding.inflate(inflater, parent, false))
            else -> NoteViewHolder(ie.setu.theshotlist.databinding.ItemShootDayNoteBinding.inflate(inflater, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = displayItems[position]
        when (holder) {
            is SceneViewHolder -> {
                val header = item as DisplayItem.SceneHeader
                val blockItems = getBlockItems(header)
                val selectedCount = blockItems.count { selectedItemIds.contains(it.id) }
                val selectionState = when {
                    selectedCount == 0 -> 0 // None
                    selectedCount == blockItems.size -> 1 // All
                    else -> 2 // Indeterminate
                }
                holder.bind(header, this, listener, isSelectionMode, selectionState)
            }
            is ShotViewHolder -> {
                val shot = item as DisplayItem.Shot
                holder.bind(shot, this, listener, isSelectionMode, selectedItemIds.contains(shot.item.id))
            }
            is BreakViewHolder -> {
                val brk = item as DisplayItem.Break
                holder.bind(brk.item, brk.startTime, this, listener, isSelectionMode, selectedItemIds.contains(brk.item.id))
            }
            is NoteViewHolder -> {
                val note = item as DisplayItem.Note
                holder.bind(note.item, this, listener, isSelectionMode, selectedItemIds.contains(note.item.id))
            }
        }
    }

    private fun getBlockItems(header: DisplayItem.SceneHeader): List<ScheduleItemModel> {
        val block = mutableListOf<ScheduleItemModel>()
        val startIndex = items.indexOfFirst { it.id == header.id }
        if (startIndex != -1) {
            block.add(items[startIndex])
            for (i in startIndex + 1 until items.size) {
                if (items[i].type == ScheduleItemType.SCENE && items[i].sceneId == header.sceneId) {
                    block.add(items[i])
                } else break
            }
        }
        return block
    }

    override fun getItemCount(): Int = displayItems.size

    class SceneViewHolder(val binding: ItemShootDaySceneBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: DisplayItem.SceneHeader, adapter: DailyScheduleAdapter, listener: DailyScheduleListener, isSelectionMode: Boolean, selectionState: Int) {
            val title = "SCENE ${item.sceneNumber}${if (item.isContinuation) " (CONT.)" else ""}"
            binding.sceneTitle.text = title
            binding.sceneSubtitle.text = "${item.locationName.uppercase()} | ${item.shotCount} SHOTS"
            
            binding.warningIcon.visibility = if (item.hasWarning && !adapter.isBacklog) View.VISIBLE else View.GONE
            
            if (adapter.isBacklog) {
                binding.timeColumn.visibility = View.GONE
            } else {
                binding.timeColumn.visibility = View.VISIBLE
                binding.startTime.text = item.startTime
                binding.duration.text = "${item.totalDuration}m"
            }

            binding.expandIcon.visibility = View.VISIBLE
            binding.expandIcon.rotation = if (item.isExpanded) 180f else 0f
            
            // Specifically allow expansion via the icon even in selection mode
            binding.expandIcon.setOnClickListener {
                adapter.toggleHeader(item.id)
                listener.onSceneClick(ScheduleItemModel(id = item.id))
            }

            binding.sceneCheckbox.visibility = if (isSelectionMode) View.VISIBLE else View.GONE
            when (selectionState) {
                0 -> binding.sceneCheckbox.setImageResource(R.drawable.ic_check_box_blank)
                1 -> binding.sceneCheckbox.setImageResource(R.drawable.ic_check_box)
                2 -> binding.sceneCheckbox.setImageResource(R.drawable.ic_indeterminate)
            }

            binding.root.setOnClickListener { 
                if (isSelectionMode) {
                    listener.onItemLongClick(ScheduleItemModel(id = item.id), isBlock = true)
                } else {
                    adapter.toggleHeader(item.id)
                    listener.onSceneClick(ScheduleItemModel(id = item.id))
                }
            }
            
            binding.root.setOnLongClickListener {
                listener.onItemLongClick(ScheduleItemModel(id = item.id), isBlock = true)
                true
            }

            binding.sceneCheckbox.setOnClickListener {
                listener.onItemLongClick(ScheduleItemModel(id = item.id), isBlock = true)
            }

            if (adapter.isBacklog) {
                binding.dragHandle.visibility = View.GONE
            } else {
                binding.dragHandle.visibility = View.VISIBLE
                binding.dragHandle.setOnTouchListener { _, event ->
                    if (event.actionMasked == android.view.MotionEvent.ACTION_DOWN) {
                        listener.onStartDrag(this)
                    }
                    false
                }
            }
        }
    }

    class ShotViewHolder(val binding: ItemShootDayShotBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: DisplayItem.Shot, adapter: DailyScheduleAdapter, listener: DailyScheduleListener, isSelectionMode: Boolean, isSelected: Boolean) {
            val context = binding.root.context
            val displayName = getShotDisplayName(item.shot.name)
            binding.shotTitle.text = context.getString(R.string.label_shot_id, item.sceneNumber, displayName) + " - ${item.shot.size}"
            binding.shotSubtitle.text = "${item.shot.size} | ${item.shot.movement}"
            
            if (adapter.isBacklog) {
                binding.timeColumn.visibility = View.GONE
                binding.btnFilmed.visibility = View.GONE
            } else {
                binding.timeColumn.visibility = View.VISIBLE
                binding.btnFilmed.visibility = View.VISIBLE
                binding.startTime.text = item.startTime
                binding.duration.text = "${item.item.durationMinutes}m"
            }
            
            binding.warningIcon.visibility = if (item.item.durationMinutes <= 0 && !adapter.isBacklog) View.VISIBLE else View.GONE
            
            binding.shotCheckbox.visibility = if (isSelectionMode) View.VISIBLE else View.GONE
            binding.shotCheckbox.isChecked = isSelected

            // Strikethrough and Transparency logic
            if (item.shot.isFilmed) {
                binding.shotTitle.paintFlags = binding.shotTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                binding.shotSubtitle.paintFlags = binding.shotSubtitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                
                // Dimming the content specifically as requested
                binding.shotTitle.alpha = 0.5f
                binding.shotSubtitle.alpha = 0.5f
                binding.startTime.alpha = 0.5f
                binding.duration.alpha = 0.5f
                binding.btnFilmed.alpha = 0.5f
                
                // Keep the card root at full alpha to maintain visual consistency of the grid/list structure
                binding.root.alpha = 1.0f
                
                binding.btnFilmed.setImageResource(R.drawable.ic_check_circle)
                binding.btnFilmed.setColorFilter(androidx.core.content.ContextCompat.getColor(context, R.color.success_primary))
            } else {
                binding.shotTitle.paintFlags = binding.shotTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                binding.shotSubtitle.paintFlags = binding.shotSubtitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                
                binding.shotTitle.alpha = 1.0f
                binding.shotSubtitle.alpha = 1.0f
                binding.startTime.alpha = 1.0f
                binding.duration.alpha = 1.0f
                binding.btnFilmed.alpha = 1.0f
                binding.root.alpha = 1.0f
                
                binding.btnFilmed.setImageResource(R.drawable.ic_circle_outline)
                val typedValue = TypedValue()
                context.theme.resolveAttribute(R.attr.projectAccentColor, typedValue, true)
                binding.btnFilmed.setColorFilter(typedValue.data)
            }

            binding.btnFilmed.setOnClickListener {
                listener.onShotToggle(item.shot.id, !item.shot.isFilmed)
            }
            
            binding.root.setOnClickListener {
                if (isSelectionMode) {
                    listener.onItemLongClick(item.item)
                } else {
                    listener.onShotClick(item.item)
                }
            }
            
            binding.root.setOnLongClickListener {
                listener.onItemLongClick(item.item)
                true
            }
            
            binding.shotCheckbox.setOnClickListener {
                listener.onItemLongClick(item.item)
            }

            if (adapter.isBacklog) {
                binding.dragHandle.visibility = View.GONE
            } else {
                binding.dragHandle.visibility = View.VISIBLE
                binding.dragHandle.setOnTouchListener { _, event ->
                    if (event.actionMasked == android.view.MotionEvent.ACTION_DOWN) {
                        listener.onStartDrag(this)
                    }
                    false
                }
            }
        }
    }

    class BreakViewHolder(val binding: ItemShootDayBreakBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ScheduleItemModel, startTime: String, adapter: DailyScheduleAdapter, listener: DailyScheduleListener, isSelectionMode: Boolean, isSelected: Boolean) {
            binding.breakTitle.text = "--- ${item.title.uppercase()} ---"
            
            if (adapter.isBacklog) {
                binding.timeColumn.visibility = View.GONE
            } else {
                binding.timeColumn.visibility = View.VISIBLE
                binding.startTime.text = startTime
                binding.duration.text = "${item.durationMinutes}m"
            }
            
            binding.breakCheckbox.visibility = if (isSelectionMode) View.VISIBLE else View.GONE
            binding.breakCheckbox.isChecked = isSelected

            binding.root.setOnClickListener {
                if (isSelectionMode) {
                    listener.onItemLongClick(item)
                } else {
                    listener.onBreakClick(item)
                }
            }
            
            binding.root.setOnLongClickListener {
                listener.onItemLongClick(item)
                true
            }
            
            binding.breakCheckbox.setOnClickListener {
                listener.onItemLongClick(item)
            }

            if (adapter.isBacklog) {
                binding.dragHandle.visibility = View.GONE
            } else {
                binding.dragHandle.visibility = View.VISIBLE
                binding.dragHandle.setOnTouchListener { _, event ->
                    if (event.actionMasked == android.view.MotionEvent.ACTION_DOWN) {
                        listener.onStartDrag(this)
                    }
                    false
                }
            }
        }
    }

    class NoteViewHolder(val binding: ie.setu.theshotlist.databinding.ItemShootDayNoteBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ScheduleItemModel, adapter: DailyScheduleAdapter, listener: DailyScheduleListener, isSelectionMode: Boolean, isSelected: Boolean) {
            binding.noteTitle.text = item.title
            
            binding.noteCheckbox.visibility = if (isSelectionMode) View.VISIBLE else View.GONE
            binding.noteCheckbox.isChecked = isSelected

            binding.root.setOnClickListener {
                if (isSelectionMode) {
                    listener.onItemLongClick(item)
                } else {
                    listener.onBreakClick(item) // Reusing onBreakClick for now
                }
            }
            
            binding.root.setOnLongClickListener {
                listener.onItemLongClick(item)
                true
            }
            
            binding.noteCheckbox.setOnClickListener {
                listener.onItemLongClick(item)
            }

            if (adapter.isBacklog) {
                binding.dragHandle.visibility = View.GONE
            } else {
                binding.dragHandle.visibility = View.VISIBLE
                binding.dragHandle.setOnTouchListener { _, event ->
                    if (event.actionMasked == android.view.MotionEvent.ACTION_DOWN) {
                        listener.onStartDrag(this)
                    }
                    false
                }
            }
        }
    }
}
