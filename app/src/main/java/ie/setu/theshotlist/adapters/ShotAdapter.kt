package ie.setu.theshotlist.adapters

import android.net.Uri
import android.text.Html
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso
import ie.setu.theshotlist.R
import ie.setu.theshotlist.databinding.CardShotBinding
import ie.setu.theshotlist.models.ShotModel
import java.util.Collections

interface ShotListener {
    fun onShotClick(shot: ShotModel)
    fun onShotLongClick(shot: ShotModel)
    fun onStartDrag(viewHolder: RecyclerView.ViewHolder)
}

class ShotAdapter(private var shots: List<ShotModel>, private val listener: ShotListener) :
    RecyclerView.Adapter<ShotAdapter.MainHolder>() {

    var isSelectionMode = false
    val selectedShotIds = mutableSetOf<Long>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MainHolder {
        val binding = CardShotBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MainHolder(binding)
    }

    override fun onBindViewHolder(holder: MainHolder, position: Int) {
        val shot = shots[holder.adapterPosition]
        holder.bind(shot, listener, isSelectionMode, selectedShotIds.contains(shot.id))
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

    fun onItemMove(fromPosition: Int, toPosition: Int): Boolean {
        if (fromPosition < toPosition) {
            for (i in fromPosition until toPosition) {
                Collections.swap(shots, i, i + 1)
            }
        } else {
            for (i in fromPosition downTo toPosition + 1) {
                Collections.swap(shots, i, i - 1)
            }
        }
        notifyItemMoved(fromPosition, toPosition)
        return true
    }

    class MainHolder(private val binding: CardShotBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(shot: ShotModel, listener: ShotListener, isSelectionMode: Boolean, isSelected: Boolean) {
            val context = binding.root.context
            binding.shotName.text = shot.name
            
            if (shot.description.isEmpty()) {
                binding.shotDescription.text = Html.fromHtml(context.getString(R.string.label_noDescription), Html.FROM_HTML_MODE_LEGACY)
            } else {
                binding.shotDescription.text = shot.description
            }

            binding.shotSize.text = Html.fromHtml(context.getString(R.string.label_shotSize, shot.size), Html.FROM_HTML_MODE_LEGACY)
            binding.shotMovement.text = Html.fromHtml(context.getString(R.string.label_shotMovement, shot.movement), Html.FROM_HTML_MODE_LEGACY)

            if (shot.image != Uri.EMPTY) {
                Picasso.get()
                    .load(shot.image)
                    .placeholder(R.drawable.ic_launcher_background)
                    .error(R.drawable.ic_launcher_background)
                    .into(binding.imageIcon)
            } else {
                binding.imageIcon.setImageResource(R.drawable.ic_launcher_background)
            }

            binding.shotCheckBox.visibility = if (isSelectionMode) View.VISIBLE else View.GONE
            binding.shotCheckBox.isChecked = isSelected

            binding.root.setOnClickListener { 
                if (isSelectionMode) {
                    listener.onShotLongClick(shot)
                } else {
                    listener.onShotClick(shot) 
                }
            }

            binding.root.setOnLongClickListener {
                listener.onShotLongClick(shot)
                true
            }

            binding.shotCheckBox.setOnClickListener {
                listener.onShotLongClick(shot)
            }

            binding.dragHandle.setOnTouchListener { _, event ->
                if (event.actionMasked == android.view.MotionEvent.ACTION_DOWN) {
                    listener.onStartDrag(this)
                }
                false
            }
        }
    }
}
