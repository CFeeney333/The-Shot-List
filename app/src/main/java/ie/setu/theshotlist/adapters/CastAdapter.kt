package ie.setu.theshotlist.adapters

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso
import ie.setu.theshotlist.R
import ie.setu.theshotlist.databinding.ItemCastCardBinding
import ie.setu.theshotlist.databinding.ItemCastListBinding
import ie.setu.theshotlist.models.CastModel

interface CastListener {
    fun onCastClick(cast: CastModel)
    fun onCastLongClick(cast: CastModel)
}

class CastAdapter(
    private var castMembers: List<CastModel>,
    private val listener: CastListener,
    var isListView: Boolean = true
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    var isSelectionMode = false
    val selectedCastIds = mutableSetOf<Long>()

    companion object {
        const val VIEW_TYPE_LIST = 0
        const val VIEW_TYPE_CARD = 1
    }

    override fun getItemViewType(position: Int): Int {
        return if (isListView) VIEW_TYPE_LIST else VIEW_TYPE_CARD
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == VIEW_TYPE_LIST) {
            val binding = ItemCastListBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            ListViewHolder(binding)
        } else {
            val binding = ItemCastCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            CardViewHolder(binding)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val castMember = castMembers[holder.adapterPosition]
        val isSelected = selectedCastIds.contains(castMember.id)
        if (holder is ListViewHolder) {
            holder.bind(castMember, listener, isSelectionMode, isSelected)
        } else if (holder is CardViewHolder) {
            holder.bind(castMember, listener, isSelectionMode, isSelected)
        }
    }

    override fun getItemCount(): Int = castMembers.size

    fun toggleSelection(castId: Long) {
        if (selectedCastIds.contains(castId)) {
            selectedCastIds.remove(castId)
        } else {
            selectedCastIds.add(castId)
        }
        notifyDataSetChanged()
    }

    fun selectAll() {
        if (selectedCastIds.size == castMembers.size) {
            selectedCastIds.clear()
        } else {
            selectedCastIds.clear()
            castMembers.forEach { selectedCastIds.add(it.id) }
        }
        notifyDataSetChanged()
    }

    fun clearSelection() {
        isSelectionMode = false
        selectedCastIds.clear()
        notifyDataSetChanged()
    }

    class ListViewHolder(private val binding: ItemCastListBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(cast: CastModel, listener: CastListener, isSelectionMode: Boolean, isSelected: Boolean) {
            val context = binding.root.context
            binding.scriptName.text = cast.scriptName
            binding.realName.text = cast.realName
            binding.castDetails.text = context.getString(R.string.label_cast_details, cast.gender, cast.age, cast.heightCm)
            
            if (cast.image != Uri.EMPTY) {
                Picasso.get().load(cast.image)
                    .placeholder(R.drawable.ic_shot_placeholder)
                    .error(R.drawable.ic_shot_placeholder)
                    .into(binding.castImage)
            } else {
                binding.castImage.setImageResource(R.drawable.ic_shot_placeholder)
            }

            binding.castCheckBox.visibility = if (isSelectionMode) View.VISIBLE else View.GONE
            binding.castCheckBox.isChecked = isSelected

            binding.root.setOnClickListener { if (isSelectionMode) listener.onCastLongClick(cast) else listener.onCastClick(cast) }
            binding.root.setOnLongClickListener { listener.onCastLongClick(cast); true }
            binding.castCheckBox.setOnClickListener { listener.onCastLongClick(cast) }
        }
    }

    class CardViewHolder(private val binding: ItemCastCardBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(cast: CastModel, listener: CastListener, isSelectionMode: Boolean, isSelected: Boolean) {
            val context = binding.root.context
            binding.scriptName.text = cast.scriptName
            binding.realName.text = cast.realName
            binding.castDetails.text = context.getString(R.string.label_cast_details, cast.gender, cast.age, cast.heightCm)
            
            if (cast.image != Uri.EMPTY) {
                Picasso.get().load(cast.image)
                    .placeholder(R.drawable.ic_shot_placeholder)
                    .error(R.drawable.ic_shot_placeholder)
                    .into(binding.castImage)
            } else {
                binding.castImage.setImageResource(R.drawable.ic_shot_placeholder)
            }

            binding.castCheckBox.visibility = if (isSelectionMode) View.VISIBLE else View.GONE
            binding.castCheckBox.isChecked = isSelected

            binding.root.setOnClickListener { if (isSelectionMode) listener.onCastLongClick(cast) else listener.onCastClick(cast) }
            binding.root.setOnLongClickListener { listener.onCastLongClick(cast); true }
            binding.castCheckBox.setOnClickListener { listener.onCastLongClick(cast) }
        }
    }
}
