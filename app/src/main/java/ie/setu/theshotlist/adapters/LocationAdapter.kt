package ie.setu.theshotlist.adapters

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso
import ie.setu.theshotlist.R
import ie.setu.theshotlist.databinding.CardLocationBinding
import ie.setu.theshotlist.models.LocationModel

interface LocationListener {
    fun onLocationClick(location: LocationModel)
    fun onLocationLongClick(location: LocationModel)
}

class LocationAdapter constructor(private var locations: List<LocationModel>,
                                  private val listener: LocationListener) :
    RecyclerView.Adapter<LocationAdapter.MainHolder>() {

    var isSelectionMode = false
    val selectedLocationIds = mutableSetOf<Long>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MainHolder {
        val binding = CardLocationBinding
            .inflate(LayoutInflater.from(parent.context), parent, false)

        return MainHolder(binding)
    }

    override fun onBindViewHolder(holder: MainHolder, position: Int) {
        val location = locations[holder.adapterPosition]
        holder.bind(location, listener, isSelectionMode, selectedLocationIds.contains(location.id))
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

    class MainHolder(private val binding: CardLocationBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(location: LocationModel, listener: LocationListener, isSelectionMode: Boolean, isSelected: Boolean) {
            binding.locationName.text = location.name.uppercase()
            binding.locationAddress.text = location.address
            binding.locationCoords.text = binding.root.context.getString(R.string.label_location_coords, location.lat, location.lng)
            
            if (location.image != Uri.EMPTY) {
                Picasso.get()
                    .load(location.image)
                    .placeholder(R.drawable.ic_shot_placeholder)
                    .error(R.drawable.ic_shot_placeholder)
                    .into(binding.imageIcon)
            } else {
                binding.imageIcon.setImageResource(R.drawable.ic_shot_placeholder)
            }

            binding.locationCheckBox.visibility = if (isSelectionMode) View.VISIBLE else View.GONE
            binding.locationCheckBox.isChecked = isSelected

            binding.root.setOnClickListener { 
                if (isSelectionMode) {
                    listener.onLocationLongClick(location)
                } else {
                    listener.onLocationClick(location)
                }
            }

            binding.root.setOnLongClickListener {
                listener.onLocationLongClick(location)
                true
            }

            binding.locationCheckBox.setOnClickListener {
                listener.onLocationLongClick(location)
            }
        }
    }
}
