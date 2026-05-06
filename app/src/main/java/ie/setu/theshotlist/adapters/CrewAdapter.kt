package ie.setu.theshotlist.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ie.setu.theshotlist.databinding.ItemCrewListBinding
import ie.setu.theshotlist.models.CrewModel

interface CrewListener {
    fun onCrewClick(crew: CrewModel)
    fun onCrewLongClick(crew: CrewModel)
}

class CrewAdapter(
    private var crewMembers: List<CrewModel>,
    private val listener: CrewListener
) : RecyclerView.Adapter<CrewAdapter.MainHolder>() {

    var isSelectionMode = false
    val selectedCrewIds = mutableSetOf<Long>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MainHolder {
        val binding = ItemCrewListBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MainHolder(binding)
    }

    override fun onBindViewHolder(holder: MainHolder, position: Int) {
        val crewMember = crewMembers[position]
        val isSelected = selectedCrewIds.contains(crewMember.id)
        holder.bind(crewMember, isSelected)
    }

    override fun getItemCount(): Int = crewMembers.size

    fun toggleSelection(crewId: Long) {
        if (selectedCrewIds.contains(crewId)) {
            selectedCrewIds.remove(crewId)
        } else {
            selectedCrewIds.add(crewId)
        }
        notifyDataSetChanged()
    }

    fun selectAll() {
        if (selectedCrewIds.size == crewMembers.size) {
            selectedCrewIds.clear()
        } else {
            selectedCrewIds.clear()
            crewMembers.forEach { selectedCrewIds.add(it.id) }
        }
        notifyDataSetChanged()
    }

    fun clearSelection() {
        isSelectionMode = false
        selectedCrewIds.clear()
        notifyDataSetChanged()
    }

    inner class MainHolder(private val binding: ItemCrewListBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(crew: CrewModel, isSelected: Boolean) {
            binding.crewName.text = crew.name
            binding.crewRole.text = crew.role
            binding.crewContact.text = "${crew.email} | ${crew.phone}"
            
            binding.crewCheckBox.visibility = if (isSelectionMode) View.VISIBLE else View.GONE
            binding.crewCheckBox.isChecked = isSelected

            binding.root.setOnClickListener { 
                if (isSelectionMode) listener.onCrewLongClick(crew) 
                else listener.onCrewClick(crew) 
            }
            binding.root.setOnLongClickListener { 
                listener.onCrewLongClick(crew)
                true 
            }
            binding.crewCheckBox.setOnClickListener { 
                listener.onCrewLongClick(crew) 
            }
        }
    }
}
