package ie.setu.theshotlist.adapters

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso
import ie.setu.theshotlist.R
import ie.setu.theshotlist.databinding.ItemCastCardBinding
import ie.setu.theshotlist.databinding.ItemCastListBinding
import ie.setu.theshotlist.models.CastModel

interface CastListener {
    fun onCastClick(cast: CastModel)
}

class CastAdapter(
    private var castMembers: List<CastModel>,
    private val listener: CastListener,
    var isListView: Boolean = true
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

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
        if (holder is ListViewHolder) {
            holder.bind(castMember, listener)
        } else if (holder is CardViewHolder) {
            holder.bind(castMember, listener)
        }
    }

    override fun getItemCount(): Int = castMembers.size

    class ListViewHolder(private val binding: ItemCastListBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(cast: CastModel, listener: CastListener) {
            val context = binding.root.context
            binding.scriptName.text = cast.scriptName
            binding.realName.text = cast.realName
            binding.castDetails.text = context.getString(R.string.label_cast_details, cast.gender, cast.age, cast.heightCm)
            
            if (cast.image != Uri.EMPTY) {
                Picasso.get().load(cast.image)
                    .placeholder(R.drawable.ic_shot_placeholder)
                    .into(binding.castImage)
            } else {
                binding.castImage.setImageResource(R.drawable.ic_shot_placeholder)
            }

            binding.root.setOnClickListener { listener.onCastClick(cast) }
        }
    }

    class CardViewHolder(private val binding: ItemCastCardBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(cast: CastModel, listener: CastListener) {
            val context = binding.root.context
            binding.scriptName.text = cast.scriptName
            binding.realName.text = cast.realName
            binding.castDetails.text = context.getString(R.string.label_cast_details, cast.gender, cast.age, cast.heightCm)
            
            if (cast.image != Uri.EMPTY) {
                Picasso.get().load(cast.image)
                    .placeholder(R.drawable.ic_shot_placeholder)
                    .into(binding.castImage)
            } else {
                binding.castImage.setImageResource(R.drawable.ic_shot_placeholder)
            }

            binding.root.setOnClickListener { listener.onCastClick(cast) }
        }
    }
}
