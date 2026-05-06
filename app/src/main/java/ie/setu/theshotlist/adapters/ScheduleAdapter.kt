package ie.setu.theshotlist.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ie.setu.theshotlist.R
import ie.setu.theshotlist.databinding.ItemScheduleDayBinding
import ie.setu.theshotlist.models.ShootDayModel
import ie.setu.theshotlist.models.ScheduleItemType
import java.text.SimpleDateFormat
import java.util.*

interface ScheduleListener {
    fun onShootDayClick(shootDay: ShootDayModel)
}

class ScheduleAdapter(
    private var shootDays: List<ShootDayModel>,
    private val listener: ScheduleListener
) : RecyclerView.Adapter<ScheduleAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemScheduleDayBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val shootDay = shootDays[holder.bindingAdapterPosition]
        holder.bind(shootDay, listener)
    }

    override fun getItemCount(): Int = shootDays.size

    class ViewHolder(private val binding: ItemScheduleDayBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(shootDay: ShootDayModel, listener: ScheduleListener) {
            val context = binding.root.context
            binding.dayNumber.text = context.getString(R.string.label_day_num, bindingAdapterPosition + 1)
            
            val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            binding.dayDate.text = sdf.format(shootDay.date).uppercase()
            
            binding.dayLocation.text = shootDay.location?.name?.uppercase() ?: context.getString(R.string.label_no_location)
            binding.callTime.text = context.getString(R.string.label_call_time, shootDay.callTime)
            
            val sceneCount = shootDay.items.count { it.type == ScheduleItemType.SCENE }
            val shotCount = shootDay.items.count { it.type == ScheduleItemType.SHOT }
            binding.itemCount.text = context.getString(R.string.label_schedule_stats, sceneCount, shotCount)

            binding.root.setOnClickListener { listener.onShootDayClick(shootDay) }
        }
    }
}
