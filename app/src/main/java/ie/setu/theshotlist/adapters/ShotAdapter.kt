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
import java.util.Locale

interface ShotListener {
    fun onShotClick(shot: ShotModel)
    fun onShotLongClick(shot: ShotModel)
}

class ShotAdapter(
    private var shots: List<ShotModel>, 
    private val listener: ShotListener,
    private val sceneNumber: Int
) : RecyclerView.Adapter<ShotAdapter.MainHolder>() {

    var isSelectionMode = false
    val selectedShotIds = mutableSetOf<Long>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MainHolder {
        val binding = CardShotBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MainHolder(binding)
    }

    override fun onBindViewHolder(holder: MainHolder, position: Int) {
        val shot = shots[holder.adapterPosition]
        holder.bind(shot, listener, isSelectionMode, selectedShotIds.contains(shot.id), sceneNumber)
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

    class MainHolder(private val binding: CardShotBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(shot: ShotModel, listener: ShotListener, isSelectionMode: Boolean, isSelected: Boolean, sceneNumber: Int) {
            val context = binding.root.context
            
            // Pro Setup ID: SceneNumber + Suffix (e.g. 1, 1A, 1Ai)
            // Ensure the 'i' for inserts is always lowercase in the display
            val displayName = if (shot.name.endsWith("i", ignoreCase = true)) {
                shot.name.dropLast(1) + "i"
            } else {
                shot.name
            }
            binding.shotName.text = String.format(Locale.US, "%d%s", sceneNumber, displayName)
            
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
                    .placeholder(R.drawable.ic_shot_placeholder)
                    .error(R.drawable.ic_shot_placeholder)
                    .into(binding.imageIcon)
            } else {
                binding.imageIcon.setImageResource(R.drawable.ic_shot_placeholder)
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
            
            // Remove drag handle logic as we are sorting automatically
            binding.dragHandle.visibility = View.GONE
        }
    }
}
