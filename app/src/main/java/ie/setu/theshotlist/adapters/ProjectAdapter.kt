package ie.setu.theshotlist.adapters

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso
import ie.setu.theshotlist.R
import ie.setu.theshotlist.databinding.CardProjectBinding
import ie.setu.theshotlist.models.ProjectModel

interface ProjectListener {
    fun onProjectClick(project: ProjectModel)
    fun onProjectLongClick(project: ProjectModel)
}

class ProjectAdapter(private var projects: List<ProjectModel>,
                    private val listener: ProjectListener) :
    RecyclerView.Adapter<ProjectAdapter.MainHolder>() {

    var isSelectionMode = false
    val selectedProjectIds = mutableSetOf<Long>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MainHolder {
        val binding = CardProjectBinding
            .inflate(LayoutInflater.from(parent.context), parent, false)

        return MainHolder(binding)
    }

    override fun onBindViewHolder(holder: MainHolder, position: Int) {
        val project = projects[holder.adapterPosition]
        holder.bind(project, listener, isSelectionMode, selectedProjectIds.contains(project.id))
    }

    override fun getItemCount(): Int = projects.size

    fun toggleSelection(projectId: Long) {
        if (selectedProjectIds.contains(projectId)) {
            selectedProjectIds.remove(projectId)
        } else {
            selectedProjectIds.add(projectId)
        }
        notifyDataSetChanged()
    }

    fun selectAll() {
        if (selectedProjectIds.size == projects.size) {
            selectedProjectIds.clear()
        } else {
            selectedProjectIds.clear()
            projects.forEach { selectedProjectIds.add(it.id) }
        }
        notifyDataSetChanged()
    }

    fun clearSelection() {
        isSelectionMode = false
        selectedProjectIds.clear()
        notifyDataSetChanged()
    }

    class MainHolder(private val binding: CardProjectBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(project: ProjectModel, listener: ProjectListener, isSelectionMode: Boolean, isSelected: Boolean) {
            binding.projectTitle.text = project.title
            binding.projectDescription.text = project.description

            if (project.image != Uri.EMPTY) {
                Picasso.get()
                    .load(project.image)
                    .placeholder(R.drawable.ic_shot_placeholder)
                    .error(R.drawable.ic_shot_placeholder)
                    .into(binding.imageIcon)
            } else {
                binding.imageIcon.setImageResource(R.drawable.ic_shot_placeholder)
            }
            
            binding.projectCheckBox.visibility = if (isSelectionMode) View.VISIBLE else View.GONE
            binding.projectCheckBox.isChecked = isSelected

            binding.root.setOnClickListener {
                if (isSelectionMode) {
                    listener.onProjectLongClick(project)
                } else {
                    listener.onProjectClick(project)
                }
            }
            
            binding.root.setOnLongClickListener {
                listener.onProjectLongClick(project)
                true
            }

            binding.projectCheckBox.setOnClickListener {
                listener.onProjectLongClick(project)
            }
        }
    }
}
