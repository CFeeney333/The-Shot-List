package ie.setu.theshotlist.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ie.setu.theshotlist.databinding.CardProjectBinding
import ie.setu.theshotlist.models.ProjectModel

interface ProjectListener {
    fun onProjectClick(project: ProjectModel)
    fun onDeleteProjectClick(project: ProjectModel)
}

class ProjectAdapter(private var projects: List<ProjectModel>,
                    private val listener: ProjectListener) :
    RecyclerView.Adapter<ProjectAdapter.MainHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MainHolder {
        val binding = CardProjectBinding
            .inflate(LayoutInflater.from(parent.context), parent, false)

        return MainHolder(binding)
    }

    override fun onBindViewHolder(holder: MainHolder, position: Int) {
        val project = projects[holder.adapterPosition]
        holder.bind(project, listener)
    }

    override fun getItemCount(): Int = projects.size

    class MainHolder(private val binding: CardProjectBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(project: ProjectModel, listener: ProjectListener) {
            binding.projectTitle.text = project.title
            binding.projectDescription.text = project.description
            binding.root.setOnClickListener { listener.onProjectClick(project) }
            binding.deleteProject.setOnClickListener { listener.onDeleteProjectClick(project) }
        }
    }
}
