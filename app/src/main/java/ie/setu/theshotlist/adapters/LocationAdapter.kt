package ie.setu.theshotlist.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ie.setu.theshotlist.R
import ie.setu.theshotlist.databinding.CardLocationBinding
import ie.setu.theshotlist.models.LocationModel

interface LocationListener {
    fun onLocationClick(location: LocationModel)
}

class LocationAdapter constructor(private var locations: List<LocationModel>,
                                  private val listener: LocationListener) :
    RecyclerView.Adapter<LocationAdapter.MainHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MainHolder {
        val binding = CardLocationBinding
            .inflate(LayoutInflater.from(parent.context), parent, false)

        return MainHolder(binding)
    }

    override fun onBindViewHolder(holder: MainHolder, position: Int) {
        val location = locations[holder.adapterPosition]
        holder.bind(location, listener)
    }

    override fun getItemCount(): Int = locations.size

    class MainHolder(private val binding: CardLocationBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(location: LocationModel, listener: LocationListener) {
            binding.locationName.text = location.name.uppercase()
            binding.locationAddress.text = location.address
            binding.locationCoords.text = binding.root.context.getString(R.string.label_location_coords, location.lat, location.lng)
            binding.root.setOnClickListener { listener.onLocationClick(location) }
        }
    }
}
