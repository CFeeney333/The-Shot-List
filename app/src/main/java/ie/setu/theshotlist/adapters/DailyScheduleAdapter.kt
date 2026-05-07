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
        data class SceneHeader(val item: ScheduleItemModel) : DisplayItem()
        data class Shot(val shot: ShotModel, val sceneNumber: Int) : DisplayItem()
        data class Break(val item: ScheduleItemModel) : DisplayItem()
    }

    private fun updateDisplayItems() {
        displayItems.clear()
        for (item in items) {
            when (item.type) {
                ScheduleItemType.SCENE -> {
                    displayItems.add(DisplayItem.SceneHeader(item))
                    if (item.isExpanded) {
                        val scene = project.scenes.find { it.id == item.sceneId }
                        scene?.shots?.filter { item.selectedShotIds.contains(it.id) }?.forEach {
                            displayItems.add(DisplayItem.Shot(it, scene.number))
                        }
                    }
                }
                ScheduleItemType.BREAK -> displayItems.add(DisplayItem.Break(item))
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
            is SceneViewHolder -> holder.bind((item as DisplayItem.SceneHeader).item, project, listener)
            is ShotViewHolder -> holder.bind((item as DisplayItem.Shot), listener)
            is BreakViewHolder -> holder.bind((item as DisplayItem.Break).item)
        }
    }

    override fun getItemCount(): Int = displayItems.size

    class SceneViewHolder(val binding: ItemShootDaySceneBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ScheduleItemModel, project: ProjectModel, listener: DailyScheduleListener) {
            val scene = project.scenes.find { it.id == item.sceneId }
            binding.sceneTitle.text = "SCENE ${scene?.number ?: "?"}"
            binding.sceneSubtitle.text = "${scene?.location?.name?.uppercase() ?: "???"} | ${scene?.shots?.size ?: 0} SHOTS"
            
            binding.expandIcon.rotation = if (item.isExpanded) 180f else 0f
            
            binding.root.setOnClickListener { listener.onSceneClick(item) }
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
