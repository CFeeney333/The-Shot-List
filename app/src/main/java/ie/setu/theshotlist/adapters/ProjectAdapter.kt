package ie.setu.theshotlist.adapters

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso
import ie.setu.theshotlist.R
import ie.setu.theshotlist.databinding.ItemProjectCardBinding
import ie.setu.theshotlist.databinding.ItemProjectListBinding
import ie.setu.theshotlist.models.ProjectModel
import ie.setu.theshotlist.helpers.getProjectAccentColor
import android.content.res.ColorStateList

interface ProjectListener {
    fun onProjectClick(project: ProjectModel)
    fun onProjectLongClick(project: ProjectModel)
}

class ProjectAdapter(
    private var projects: List<ProjectModel>,
    private val listener: ProjectListener,
    var isListView: Boolean = true
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    var isSelectionMode = false
    val selectedProjectIds = mutableSetOf<Long>()

    companion object {
        const val VIEW_TYPE_LIST = 0
        const val VIEW_TYPE_CARD = 1
    }

    override fun getItemViewType(position: Int): Int {
        return if (isListView) VIEW_TYPE_LIST else VIEW_TYPE_CARD
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == VIEW_TYPE_LIST) {
            val binding = ItemProjectListBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            ListViewHolder(binding)
        } else {
            val binding = ItemProjectCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            CardViewHolder(binding)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val project = projects[holder.adapterPosition]
        val isSelected = selectedProjectIds.contains(project.id)
        if (holder is ListViewHolder) {
            holder.bind(project, listener, isSelectionMode, isSelected)
        } else if (holder is CardViewHolder) {
            holder.bind(project, listener, isSelectionMode, isSelected)
        }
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

    class ListViewHolder(private val binding: ItemProjectListBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(project: ProjectModel, listener: ProjectListener, isSelectionMode: Boolean, isSelected: Boolean) {
            val context = binding.root.context
            val accentColor = context.getColor(getProjectAccentColor(project.accentColor))
            
            binding.projectTitle.text = project.title
            binding.projectDescription.text = project.description
            binding.projectTitle.setTextColor(accentColor)

            binding.projectCheckBox.visibility = if (isSelectionMode) View.VISIBLE else View.GONE
            binding.projectCheckBox.isChecked = isSelected
            binding.projectCheckBox.buttonTintList = ColorStateList.valueOf(accentColor)

            binding.root.setOnClickListener {
                if (isSelectionMode) listener.onProjectLongClick(project) else listener.onProjectClick(project)
            }
            binding.root.setOnLongClickListener { listener.onProjectLongClick(project); true }
            binding.projectCheckBox.setOnClickListener { listener.onProjectLongClick(project) }
        }
    }

    class CardViewHolder(private val binding: ItemProjectCardBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(project: ProjectModel, listener: ProjectListener, isSelectionMode: Boolean, isSelected: Boolean) {
            val context = binding.root.context
            val accentColor = context.getColor(getProjectAccentColor(project.accentColor))
            
            binding.projectTitle.text = project.title
            binding.projectDescription.text = project.description
            binding.projectTitle.setTextColor(accentColor)

            if (project.image != Uri.EMPTY) {
                Picasso.get().load(project.image)
                    .placeholder(R.drawable.ic_shot_placeholder)
                    .error(R.drawable.ic_shot_placeholder)
                    .into(binding.imageIcon)
            } else {
                binding.imageIcon.setImageResource(R.drawable.ic_shot_placeholder)
            }
            
            binding.projectCheckBox.visibility = if (isSelectionMode) View.VISIBLE else View.GONE
            binding.projectCheckBox.isChecked = isSelected
            binding.projectCheckBox.buttonTintList = ColorStateList.valueOf(accentColor)

            binding.root.setOnClickListener {
                if (isSelectionMode) listener.onProjectLongClick(project) else listener.onProjectClick(project)
            }
            binding.root.setOnLongClickListener { listener.onProjectLongClick(project); true }
            binding.projectCheckBox.setOnClickListener { listener.onProjectLongClick(project) }
        }
    }
}
