package ie.setu.theshotlist.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ie.setu.theshotlist.R
import ie.setu.theshotlist.databinding.CardSceneBinding
import ie.setu.theshotlist.models.SceneModel

interface SceneListener {
    fun onSceneClick(scene: SceneModel)
}

class SceneAdapter(private var scenes: List<SceneModel>, private val listener: SceneListener) :
    RecyclerView.Adapter<SceneAdapter.MainHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MainHolder {
        val binding = CardSceneBinding
            .inflate(LayoutInflater.from(parent.context), parent, false)
        return MainHolder(binding)
    }

    override fun onBindViewHolder(holder: MainHolder, position: Int) {
        val scene = scenes[holder.adapterPosition]
        holder.bind(scene, listener)
    }

    override fun getItemCount(): Int = scenes.size

    class MainHolder(private val binding: CardSceneBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(scene: SceneModel, listener: SceneListener) {
            binding.sceneName.text = scene.name
            binding.sceneDescription.text = scene.description
            binding.sceneLocation.text = binding.root.context.getString(R.string.label_sceneLocation, scene.environment, scene.location, scene.timeOfDay)
            binding.root.setOnClickListener { listener.onSceneClick(scene) }
        }
    }
}
