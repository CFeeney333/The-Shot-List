package ie.setu.theshotlist.adapters

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso
import ie.setu.theshotlist.R
import ie.setu.theshotlist.databinding.ItemLocationCardBinding
import ie.setu.theshotlist.databinding.ItemLocationListBinding
import ie.setu.theshotlist.models.LocationModel

interface LocationListener {
    fun onLocationClick(location: LocationModel)
    fun onLocationLongClick(location: LocationModel)
}

class LocationAdapter(
    private var locations: List<LocationModel>,
    private val listener: LocationListener,
    var isListView: Boolean = true
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    var isSelectionMode = false
    val selectedLocationIds = mutableSetOf<Long>()

    companion object {
        const val VIEW_TYPE_LIST = 0
        const val VIEW_TYPE_CARD = 1
    }

    override fun getItemViewType(position: Int): Int {
        return if (isListView) VIEW_TYPE_LIST else VIEW_TYPE_CARD
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == VIEW_TYPE_LIST) {
            val binding = ItemLocationListBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            ListViewHolder(binding)
        } else {
            val binding = ItemLocationCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            CardViewHolder(binding)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val location = locations[holder.adapterPosition]
        val isSelected = selectedLocationIds.contains(location.id)
        if (holder is ListViewHolder) {
            holder.bind(location, listener, isSelectionMode, isSelected)
        } else if (holder is CardViewHolder) {
            holder.bind(location, listener, isSelectionMode, isSelected)
        }
    }

    override fun getItemCount(): Int = locations.size

    fun toggleSelection(locationId: Long) {
        if (selectedLocationIds.contains(locationId)) {
            selectedLocationIds.remove(locationId)
        } else {
            selectedLocationIds.add(locationId)
        }
        notifyDataSetChanged()
    }

    fun selectAll() {
        if (selectedLocationIds.size == locations.size) {
            selectedLocationIds.clear()
        } else {
            selectedLocationIds.clear()
            locations.forEach { selectedLocationIds.add(it.id) }
        }
        notifyDataSetChanged()
    }

    fun clearSelection() {
        isSelectionMode = false
        selectedLocationIds.clear()
        notifyDataSetChanged()
    }

    class ListViewHolder(private val binding: ItemLocationListBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(location: LocationModel, listener: LocationListener, isSelectionMode: Boolean, isSelected: Boolean) {
            binding.locationName.text = location.name.uppercase()
            binding.locationAddress.text = location.address
            binding.locationCoords.text = binding.root.context.getString(R.string.label_location_coords, location.lat, location.lng)

            binding.locationCheckBox.visibility = if (isSelectionMode) View.VISIBLE else View.GONE
            binding.locationCheckBox.isChecked = isSelected

            binding.root.setOnClickListener { 
                if (isSelectionMode) listener.onLocationLongClick(location) else listener.onLocationClick(location) 
            }
            binding.root.setOnLongClickListener { listener.onLocationLongClick(location); true }
            binding.locationCheckBox.setOnClickListener { listener.onLocationLongClick(location) }
        }
    }

    class CardViewHolder(private val binding: ItemLocationCardBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(location: LocationModel, listener: LocationListener, isSelectionMode: Boolean, isSelected: Boolean) {
            binding.locationName.text = location.name.uppercase()
            binding.locationAddress.text = location.address
            binding.locationCoords.text = binding.root.context.getString(R.string.label_location_coords, location.lat, location.lng)
            
            if (location.image != Uri.EMPTY) {
                Picasso.get().load(location.image)
                    .placeholder(R.drawable.ic_shot_placeholder)
                    .error(R.drawable.ic_shot_placeholder)
                    .into(binding.imageIcon)
            } else {
                binding.imageIcon.setImageResource(R.drawable.ic_shot_placeholder)
            }

            binding.locationCheckBox.visibility = if (isSelectionMode) View.VISIBLE else View.GONE
            binding.locationCheckBox.isChecked = isSelected

            binding.root.setOnClickListener { 
                if (isSelectionMode) listener.onLocationLongClick(location) else listener.onLocationClick(location) 
            }
            binding.root.setOnLongClickListener { listener.onLocationLongClick(location); true }
            binding.locationCheckBox.setOnClickListener { listener.onLocationLongClick(location) }
        }
    }
}
