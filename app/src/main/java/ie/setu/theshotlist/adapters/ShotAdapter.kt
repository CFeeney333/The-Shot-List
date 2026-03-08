package ie.setu.theshotlist.adapters

import android.text.Html
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ie.setu.theshotlist.R
import ie.setu.theshotlist.databinding.CardShotBinding
import ie.setu.theshotlist.models.ShotModel

interface ShotListener {
    fun onShotClick(shot: ShotModel)
    fun onDeleteClick(shot: ShotModel)
}

class ShotAdapter(private var shots: List<ShotModel>, private val listener: ShotListener) :
    RecyclerView.Adapter<ShotAdapter.MainHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MainHolder {
        val binding = CardShotBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MainHolder(binding)
    }

    override fun onBindViewHolder(holder: MainHolder, position: Int) {
        val shot = shots[holder.adapterPosition]
        holder.bind(shot, listener)
    }

    override fun getItemCount(): Int = shots.size

    fun filterList(filteredList: List<ShotModel>) {
        shots = filteredList
        notifyDataSetChanged()
    }

    class MainHolder(private val binding: CardShotBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(shot: ShotModel, listener: ShotListener) {
            val context = binding.root.context
            binding.shotName.text = shot.name
            
            if (shot.description.isEmpty()) {
                binding.shotDescription.text = Html.fromHtml(context.getString(R.string.label_noDescription), Html.FROM_HTML_MODE_LEGACY)
            } else {
                binding.shotDescription.text = shot.description
            }

            binding.shotSize.text = Html.fromHtml(context.getString(R.string.label_shotSize, shot.size), Html.FROM_HTML_MODE_LEGACY)
            binding.shotMovement.text = Html.fromHtml(context.getString(R.string.label_shotMovement, shot.movement), Html.FROM_HTML_MODE_LEGACY)

            binding.root.setOnClickListener { listener.onShotClick(shot) }
            binding.btnDelete.setOnClickListener { listener.onDeleteClick(shot) }
        }
    }
}
