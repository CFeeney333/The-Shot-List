package ie.setu.theshotlist.adapters

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso
import ie.setu.theshotlist.R
import ie.setu.theshotlist.databinding.ItemCastListBinding
import ie.setu.theshotlist.models.CastModel

interface CastListener {
    fun onCastClick(cast: CastModel)
}

class CastAdapter(
    private var castMembers: List<CastModel>,
    private val listener: CastListener
) : RecyclerView.Adapter<CastAdapter.MainHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MainHolder {
        val binding = ItemCastListBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MainHolder(binding)
    }

    override fun onBindViewHolder(holder: MainHolder, position: Int) {
        val castMember = castMembers[holder.adapterPosition]
        holder.bind(castMember, listener)
    }

    override fun getItemCount(): Int = castMembers.size

    class MainHolder(private val binding: ItemCastListBinding) :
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
