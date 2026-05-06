package ie.setu.theshotlist.adapters

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ie.setu.theshotlist.R
import ie.setu.theshotlist.databinding.ItemScheduleStripBinding
import ie.setu.theshotlist.databinding.ItemScheduleShotStripBinding
import ie.setu.theshotlist.models.ProjectModel
import ie.setu.theshotlist.models.ScheduleItemModel
import ie.setu.theshotlist.models.ScheduleItemType
import java.util.*

interface ScheduleItemListener {
    fun onScheduleItemClick(item: ScheduleItemModel)
    fun onScheduleItemToggleComplete(item: ScheduleItemModel, isCompleted: Boolean)
    fun onScheduleItemLongClick(item: ScheduleItemModel)
}

class ScheduleItemAdapter(
    private var items: List<ScheduleItemModel>,
    private val project: ProjectModel,
    private val listener: ScheduleItemListener
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    var selectedItemId: Long = -1L

    companion object {
        const val VIEW_TYPE_BLOCK = 0
        const val VIEW_TYPE_SHOT = 1
    }

    override fun getItemViewType(position: Int): Int {
        return if (items[position].type == ScheduleItemType.SHOT) VIEW_TYPE_SHOT else VIEW_TYPE_BLOCK
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == VIEW_TYPE_SHOT) {
            val binding = ItemScheduleShotStripBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            ShotViewHolder(binding)
        } else {
            val binding = ItemScheduleStripBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            BlockViewHolder(binding)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = items[holder.bindingAdapterPosition]
        val isSelected = item.id == selectedItemId
        if (holder is ShotViewHolder) {
            holder.bind(item, project, listener)
        } else if (holder is BlockViewHolder) {
            holder.bind(item, project, listener, isSelected)
        }
    }

    override fun getItemCount(): Int = items.size

    class BlockViewHolder(private val binding: ItemScheduleStripBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: ScheduleItemModel, project: ProjectModel, listener: ScheduleItemListener, isSelected: Boolean = false) {
            val context = binding.root.context
            binding.stripTime.text = item.startTime
            
            when (item.type) {
                ScheduleItemType.SCENE -> {
                    val scene = project.scenes.find { it.id == item.sceneId }
                    if (scene != null) {
                        binding.stripTitle.text = context.getString(R.string.label_strip_scene, scene.number, scene.location.name.uppercase())
                        binding.stripSubtitle.text = context.getString(R.string.label_strip_scene_subtitle, scene.shots.size, item.durationMinutes)
                        
                        if (isSelected) {
                            binding.root.setCardBackgroundColor(context.getColor(R.color.accent_primary))
                            binding.stripTitle.setTextColor(context.getColor(R.color.white))
                            binding.stripSubtitle.setTextColor(context.getColor(R.color.white))
                            binding.stripTime.setTextColor(context.getColor(R.color.white))
                        } else {
                            binding.root.setCardBackgroundColor(context.getColor(R.color.studio_surface))
                            binding.stripTitle.setTextColor(context.getColor(R.color.text_primary))
                            binding.stripSubtitle.setTextColor(context.getColor(R.color.text_secondary))
                            binding.stripTime.setTextColor(context.getColor(R.color.accent_primary))
                        }
                    } else {
                        binding.stripTitle.text = "SCENE NOT FOUND"
                        binding.stripSubtitle.text = ""
                    }
                }
                ScheduleItemType.BREAK -> {
                    binding.stripTitle.text = item.title.uppercase()
                    binding.stripSubtitle.text = context.getString(R.string.label_strip_break_subtitle, item.durationMinutes)
                    binding.root.setCardBackgroundColor(context.getColor(R.color.bg_primary))
                }
                ScheduleItemType.MOVE -> {
                    binding.stripTitle.text = context.getString(R.string.label_strip_move, item.title.uppercase())
                    binding.stripSubtitle.text = context.getString(R.string.label_strip_move_subtitle, item.durationMinutes)
                }
                else -> {}
            }

            binding.root.setOnClickListener { listener.onScheduleItemClick(item) }
            binding.root.setOnLongClickListener { 
                listener.onScheduleItemLongClick(item)
                true
            }
        }
    }

    class ShotViewHolder(private val binding: ItemScheduleShotStripBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: ScheduleItemModel, project: ProjectModel, listener: ScheduleItemListener) {
            val context = binding.root.context
            val shot = project.scenes.flatMap { it.shots }.find { it.id == item.shotId }
            val scene = project.scenes.find { it.id == item.sceneId }

            if (shot != null && scene != null) {
                binding.shotTitle.text = context.getString(R.string.label_shot_id, scene.number, shot.name.ifEmpty { "" })
                binding.shotDescription.text = shot.description
                binding.shotDuration.text = "${item.durationMinutes}m"
                
                binding.shotDone.isChecked = item.isCompleted
                updateStrikeThrough(item.isCompleted)

                binding.shotDone.setOnCheckedChangeListener { _, isChecked ->
                    listener.onScheduleItemToggleComplete(item, isChecked)
                    updateStrikeThrough(isChecked)
                }
            }

            binding.root.setOnClickListener { listener.onScheduleItemClick(item) }
            binding.root.setOnLongClickListener { 
                listener.onScheduleItemLongClick(item)
                true
            }
        }

        private fun updateStrikeThrough(isCompleted: Boolean) {
            if (isCompleted) {
                binding.shotTitle.paintFlags = binding.shotTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                binding.shotTitle.alpha = 0.5f
            } else {
                binding.shotTitle.paintFlags = binding.shotTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                binding.shotTitle.alpha = 1.0f
            }
        }
    }
}
