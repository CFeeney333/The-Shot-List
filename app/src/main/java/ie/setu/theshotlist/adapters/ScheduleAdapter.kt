package ie.setu.theshotlist.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ie.setu.theshotlist.R
import ie.setu.theshotlist.databinding.ItemBacklogBinding
import ie.setu.theshotlist.databinding.ItemScheduleDayBinding
import ie.setu.theshotlist.models.ShootDayModel
import java.text.SimpleDateFormat
import java.util.*

interface ScheduleListener {
    fun onShootDayClick(shootDay: ShootDayModel)
    fun onShootDayLongClick(shootDay: ShootDayModel)
    fun onBacklogClick()
}

data class BacklogData(
    val shotCount: Int,
    val totalMinutes: Int
)

class ScheduleAdapter(
    private var shootDays: List<Pair<ShootDayModel, Int>>,
    private val backlog: BacklogData?,
    private val totalDaysInProject: Int,
    private val listener: ScheduleListener
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val VIEW_TYPE_BACKLOG = 0
        private const val VIEW_TYPE_DAY = 1
    }

    var isSelectionMode = false
    val selectedDayIds = mutableSetOf<Long>()

    override fun getItemViewType(position: Int): Int {
        return if (backlog != null && position == 0) VIEW_TYPE_BACKLOG else VIEW_TYPE_DAY
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == VIEW_TYPE_BACKLOG) {
            val binding = ItemBacklogBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            BacklogViewHolder(binding)
        } else {
            val binding = ItemScheduleDayBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            ViewHolder(binding)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is BacklogViewHolder) {
            holder.bind(backlog!!, listener)
        } else if (holder is ViewHolder) {
            val actualPos = if (backlog != null) position - 1 else position
            val (shootDay, dayNumber) = shootDays[actualPos]
            val isSelected = selectedDayIds.contains(shootDay.id)
            holder.bind(shootDay, dayNumber, totalDaysInProject, listener, isSelectionMode, isSelected)
        }
    }

    override fun getItemCount(): Int = shootDays.size + (if (backlog != null) 1 else 0)

    fun toggleSelection(dayId: Long) {
        if (selectedDayIds.contains(dayId)) {
            selectedDayIds.remove(dayId)
        } else {
            selectedDayIds.add(dayId)
        }
        notifyDataSetChanged()
    }

    fun selectAll() {
        if (selectedDayIds.size == shootDays.size) {
            selectedDayIds.clear()
        } else {
            selectedDayIds.clear()
            shootDays.forEach { (day, _) -> selectedDayIds.add(day.id) }
        }
        notifyDataSetChanged()
    }

    fun clearSelection() {
        isSelectionMode = false
        selectedDayIds.clear()
        notifyDataSetChanged()
    }

    class ViewHolder(private val binding: ItemScheduleDayBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(shootDay: ShootDayModel, dayNumber: Int, totalDays: Int, listener: ScheduleListener, isSelectionMode: Boolean, isSelected: Boolean) {
            val context = binding.root.context
            binding.dayNumber.text = context.getString(R.string.label_day_num, dayNumber)
            binding.dayTotal.text = context.getString(R.string.label_day_total, totalDays)
            
            val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            binding.dayDate.text = sdf.format(shootDay.date).uppercase()
            
            binding.callTime.text = context.getString(R.string.label_call_time, shootDay.callTime)

            binding.dayCheckBox.visibility = if (isSelectionMode) View.VISIBLE else View.GONE
            binding.dayCheckBox.isChecked = isSelected

            binding.root.setOnClickListener { 
                if (isSelectionMode) listener.onShootDayLongClick(shootDay) else listener.onShootDayClick(shootDay) 
            }
            binding.root.setOnLongClickListener { 
                listener.onShootDayLongClick(shootDay)
                true 
            }
            binding.dayCheckBox.setOnClickListener { listener.onShootDayLongClick(shootDay) }
        }
    }

    class BacklogViewHolder(private val binding: ItemBacklogBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(backlog: BacklogData, listener: ScheduleListener) {
            val context = binding.root.context
            binding.backlogShotCount.text = context.getString(R.string.label_backlog_shots_remaining, backlog.shotCount)
            
            val hours = backlog.totalMinutes / 60
            val mins = backlog.totalMinutes % 60
            binding.backlogTime.text = context.getString(R.string.label_backlog_est_time, hours, mins)

            binding.root.setOnClickListener { listener.onBacklogClick() }
        }
    }
}
