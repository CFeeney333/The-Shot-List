package ie.setu.theshotlist.models

import android.content.Context
import android.net.Uri
import com.google.gson.*
import com.google.gson.reflect.TypeToken
import ie.setu.theshotlist.helpers.*
import java.util.*

const val PROJECT_JSON_FILE = "projects.json"
val projectGsonBuilder: Gson = GsonBuilder().setPrettyPrinting()
    .registerTypeAdapter(Uri::class.java, UriParser())
    .create()
val projectListType = object : TypeToken<ArrayList<ProjectModel>>() {}.type

class ProjectJSONStore(private val context: Context) : ProjectStore {

    var projects = mutableListOf<ProjectModel>()

    init {
        if (exists(context, PROJECT_JSON_FILE)) {
            deserialize()
        }
    }

    override fun findAll(): List<ProjectModel> {
        return projects.sortedByDescending { it.lastOpened }
    }

    override fun create(project: ProjectModel) {
        project.id = generateRandomId()
        project.lastOpened = System.currentTimeMillis()
        projects.add(project)
        serialize()
    }

    override fun update(project: ProjectModel) {
        val foundProject: ProjectModel? = projects.find { p -> p.id == project.id }
        if (foundProject != null) {
            foundProject.title = project.title
            foundProject.description = project.description
            foundProject.scenes = project.scenes
            foundProject.locations = project.locations
            foundProject.cast = project.cast
            foundProject.crew = project.crew
            foundProject.schedule = project.schedule
            foundProject.scheduledItems = project.scheduledItems
            foundProject.image = project.image
            foundProject.lastOpened = project.lastOpened
            foundProject.accentColor = project.accentColor
            serialize()
        }
    }

    override fun delete(project: ProjectModel) {
        projects.remove(project)
        serialize()
    }

    override fun deleteAll() {
        projects.clear()
        serialize()
    }

    override fun findById(id: Long): ProjectModel? {
        return projects.find { it.id == id }
    }

    private fun serialize() {
        val jsonString = projectGsonBuilder.toJson(projects, projectListType)
        write(context, PROJECT_JSON_FILE, jsonString)
    }

    private fun deserialize() {
        try {
            val jsonString = read(context, PROJECT_JSON_FILE)
            projects = projectGsonBuilder.fromJson(jsonString, projectListType)
        } catch (e: Exception) {
            // If the model changed significantly (e.g. location String -> Object),
            // reset the data to prevent crashes.
            projects = mutableListOf()
            serialize()
        }
    }
}
