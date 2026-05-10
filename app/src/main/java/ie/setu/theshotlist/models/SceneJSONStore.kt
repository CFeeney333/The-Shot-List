package ie.setu.theshotlist.models

import android.content.Context
import android.net.Uri
import com.google.gson.*
import com.google.gson.reflect.TypeToken
import ie.setu.theshotlist.helpers.*
import java.util.*

const val SCENE_JSON_FILE = "scenes.json"
val sceneGsonBuilder: Gson = GsonBuilder().setPrettyPrinting()
    .registerTypeAdapter(Uri::class.java, UriParser())
    .create()
val sceneListType = object : TypeToken<ArrayList<SceneModel>>() {}.type

class SceneJSONStore(private val context: Context) : SceneStore {

    var scenes = mutableListOf<SceneModel>()

    init {
        if (exists(context, SCENE_JSON_FILE)) {
            deserialize()
        }
    }

    override fun findAll(): List<SceneModel> {
        return scenes
    }

    override fun create(scene: SceneModel) {
        scene.id = generateRandomId()
        scenes.add(scene)
        serialize()
    }

    override fun update(scene: SceneModel) {
        val foundScene: SceneModel? = scenes.find { p -> p.id == scene.id }
        if (foundScene != null) {
            foundScene.number = scene.number
            foundScene.description = scene.description
            foundScene.location = scene.location
            foundScene.environment = scene.environment
            foundScene.timeOfDay = scene.timeOfDay
            foundScene.cast = scene.cast
            foundScene.shots = scene.shots
            serialize()
        }
    }

    override fun delete(scene: SceneModel) {
        scenes.remove(scene)
        serialize()
    }

    override fun deleteAll() {
        scenes.clear()
        serialize()
    }

    override fun findById(id: Long): SceneModel? {
        return scenes.find { it.id == id }
    }

    private fun serialize() {
        val jsonString = sceneGsonBuilder.toJson(scenes, sceneListType)
        write(context, SCENE_JSON_FILE, jsonString)
    }

    private fun deserialize() {
        try {
            val jsonString = read(context, SCENE_JSON_FILE)
            scenes = sceneGsonBuilder.fromJson(jsonString, sceneListType)
        } catch (e: Exception) {
            scenes = mutableListOf()
            serialize()
        }
    }
}
