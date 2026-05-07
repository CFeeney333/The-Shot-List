package ie.setu.theshotlist.adapters

import android.graphics.Paint
import android.net.Uri
import android.text.Html
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso
import ie.setu.theshotlist.R
import ie.setu.theshotlist.databinding.ItemShotCardBinding
import ie.setu.theshotlist.databinding.ItemShotListBinding
import ie.setu.theshotlist.models.ShotModel

interface ShotListener {
    fun onShotClick(shot: ShotModel)
    fun onShotLongClick(shot: ShotModel)
    fun onShotToggleFilmed(shot: ShotModel)
}

class ShotAdapter(
    private var shots: List<ShotModel>, 
    private val listener: ShotListener,
    private val sceneNumber: Int,
    var isListView: Boolean = true
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    var isSelectionMode = false
    val selectedShotIds = mutableSetOf<Long>()

    companion object {
        const val VIEW_TYPE_LIST = 0
        const val VIEW_TYPE_CARD = 1
    }

    override fun getItemViewType(position: Int): Int {
        return if (isListView) VIEW_TYPE_LIST else VIEW_TYPE_CARD
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == VIEW_TYPE_LIST) {
            val binding = ItemShotListBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            ListViewHolder(binding)
        } else {
            val binding = ItemShotCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            CardViewHolder(binding)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val shot = shots[holder.adapterPosition]
        val isSelected = selectedShotIds.contains(shot.id)
        if (holder is ListViewHolder) {
            holder.bind(shot, listener, isSelectionMode, isSelected, sceneNumber)
        } else if (holder is CardViewHolder) {
            holder.bind(shot, listener, isSelectionMode, isSelected, sceneNumber)
        }
    }

    override fun getItemCount(): Int = shots.size

    fun filterList(filteredList: List<ShotModel>) {
        shots = filteredList
        notifyDataSetChanged()
    }

    fun toggleSelection(shotId: Long) {
        if (selectedShotIds.contains(shotId)) {
            selectedShotIds.remove(shotId)
        } else {
            selectedShotIds.add(shotId)
        }
        notifyDataSetChanged()
    }

    fun selectAll() {
        if (selectedShotIds.size == shots.size) {
            selectedShotIds.clear()
        } else {
            selectedShotIds.clear()
            shots.forEach { selectedShotIds.add(it.id) }
        }
        notifyDataSetChanged()
    }

    fun clearSelection() {
        isSelectionMode = false
        selectedShotIds.clear()
        notifyDataSetChanged()
    }

    class ListViewHolder(private val binding: ItemShotListBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(shot: ShotModel, listener: ShotListener, isSelectionMode: Boolean, isSelected: Boolean, sceneNumber: Int) {
            val context = binding.root.context
            val displayName = if (shot.name.endsWith("i", ignoreCase = true)) shot.name.dropLast(1) + "i" else shot.name
            binding.shotName.text = context.getString(R.string.label_shot_id, sceneNumber, displayName)
            
            if (shot.description.isEmpty()) {
                binding.shotDescription.text = Html.fromHtml(context.getString(R.string.label_noDescription), Html.FROM_HTML_MODE_LEGACY)
            } else {
                binding.shotDescription.text = shot.description
            }

            binding.shotSize.text = Html.fromHtml(context.getString(R.string.label_shotSize, shot.size), Html.FROM_HTML_MODE_LEGACY)
            binding.shotMovement.text = Html.fromHtml(context.getString(R.string.label_shotMovement, shot.movement), Html.FROM_HTML_MODE_LEGACY)

            if (shot.cast.isNotEmpty()) {
                val castList = shot.cast.joinToString(", ") { it.scriptName }
                binding.shotCast.text = Html.fromHtml(context.getString(R.string.label_shotCast, castList), Html.FROM_HTML_MODE_LEGACY)
                binding.shotCast.visibility = View.VISIBLE
            } else {
                binding.shotCast.visibility = View.GONE
            }

            binding.shotCheckBox.visibility = if (isSelectionMode) View.VISIBLE else View.GONE
            binding.shotCheckBox.isChecked = isSelected

            // Filmed Toggle Logic
            if (shot.isFilmed) {
                binding.shotName.paintFlags = binding.shotName.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                binding.shotDescription.paintFlags = binding.shotDescription.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                binding.root.alpha = 0.5f
                binding.btnFilmed.setColorFilter(context.getColor(R.color.accent_primary))
            } else {
                binding.shotName.paintFlags = binding.shotName.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                binding.shotDescription.paintFlags = binding.shotDescription.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                binding.root.alpha = 1.0f
                binding.btnFilmed.clearColorFilter()
            }

            binding.btnFilmed.setOnClickListener {
                listener.onShotToggleFilmed(shot)
            }

            binding.root.setOnClickListener { if (isSelectionMode) listener.onShotLongClick(shot) else listener.onShotClick(shot) }
            binding.root.setOnLongClickListener { listener.onShotLongClick(shot); true }
            binding.shotCheckBox.setOnClickListener { listener.onShotLongClick(shot) }
        }
    }

    class CardViewHolder(private val binding: ItemShotCardBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(shot: ShotModel, listener: ShotListener, isSelectionMode: Boolean, isSelected: Boolean, sceneNumber: Int) {
            val context = binding.root.context
            val displayName = if (shot.name.endsWith("i", ignoreCase = true)) shot.name.dropLast(1) + "i" else shot.name
            binding.shotName.text = context.getString(R.string.label_shot_id, sceneNumber, displayName)
            
            if (shot.description.isEmpty()) {
                binding.shotDescription.text = Html.fromHtml(context.getString(R.string.label_noDescription), Html.FROM_HTML_MODE_LEGACY)
            } else {
                binding.shotDescription.text = shot.description
            }

            binding.shotSize.text = Html.fromHtml(context.getString(R.string.label_shotSize, shot.size), Html.FROM_HTML_MODE_LEGACY)
            binding.shotMovement.text = Html.fromHtml(context.getString(R.string.label_shotMovement, shot.movement), Html.FROM_HTML_MODE_LEGACY)

            if (shot.cast.isNotEmpty()) {
                val castList = shot.cast.joinToString(", ") { it.scriptName }
                binding.shotCast.text = Html.fromHtml(context.getString(R.string.label_shotCast, castList), Html.FROM_HTML_MODE_LEGACY)
                binding.shotCast.visibility = View.VISIBLE
            } else {
                binding.shotCast.visibility = View.GONE
            }

            if (shot.image != Uri.EMPTY) {
                Picasso.get().load(shot.image)
                    .placeholder(R.drawable.ic_shot_placeholder)
                    .error(R.drawable.ic_shot_placeholder)
                    .into(binding.imageIcon)
            } else {
                binding.imageIcon.setImageResource(R.drawable.ic_shot_placeholder)
            }

            binding.shotCheckBox.visibility = if (isSelectionMode) View.VISIBLE else View.GONE
            binding.shotCheckBox.isChecked = isSelected

            // Filmed Toggle Logic
            if (shot.isFilmed) {
                binding.shotName.paintFlags = binding.shotName.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                binding.shotDescription.paintFlags = binding.shotDescription.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                binding.root.alpha = 0.5f
                binding.btnFilmed.setColorFilter(context.getColor(R.color.accent_primary))
            } else {
                binding.shotName.paintFlags = binding.shotName.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                binding.shotDescription.paintFlags = binding.shotDescription.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                binding.root.alpha = 1.0f
                binding.btnFilmed.clearColorFilter()
            }

            binding.btnFilmed.setOnClickListener {
                listener.onShotToggleFilmed(shot)
            }

            binding.root.setOnClickListener { if (isSelectionMode) listener.onShotLongClick(shot) else listener.onShotClick(shot) }
            binding.root.setOnLongClickListener { listener.onShotLongClick(shot); true }
            binding.shotCheckBox.setOnClickListener { listener.onShotLongClick(shot) }
        }
    }
}
