package ie.setu.theshotlist.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ie.setu.theshotlist.R
import ie.setu.theshotlist.databinding.ItemScheduleDayBinding
import ie.setu.theshotlist.models.ShootDayModel
import java.text.SimpleDateFormat
import java.util.*

interface ScheduleListener {
    fun onShootDayClick(shootDay: ShootDayModel)
    fun onShootDayLongClick(shootDay: ShootDayModel)
}

class ScheduleAdapter(
    private var shootDays: List<Pair<ShootDayModel, Int>>,
    private val listener: ScheduleListener
) : RecyclerView.Adapter<ScheduleAdapter.ViewHolder>() {

    var isSelectionMode = false
    val selectedDayIds = mutableSetOf<Long>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemScheduleDayBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val (shootDay, dayNumber) = shootDays[holder.bindingAdapterPosition]
        val isSelected = selectedDayIds.contains(shootDay.id)
        holder.bind(shootDay, dayNumber, listener, isSelectionMode, isSelected)
    }

    override fun getItemCount(): Int = shootDays.size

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

        fun bind(shootDay: ShootDayModel, dayNumber: Int, listener: ScheduleListener, isSelectionMode: Boolean, isSelected: Boolean) {
            val context = binding.root.context
            binding.dayNumber.text = context.getString(R.string.label_day_num, dayNumber)
            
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
}
