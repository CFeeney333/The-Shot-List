package ie.setu.theshotlist.models

import android.content.Context
import android.net.Uri
import com.google.gson.*
import com.google.gson.reflect.TypeToken
import ie.setu.theshotlist.helpers.*
import java.util.*

const val JSON_FILE = "shots.json"
val gsonBuilder: Gson = GsonBuilder().setPrettyPrinting()
    .registerTypeAdapter(Uri::class.java, UriParser())
    .create()
val listType = object : TypeToken<ArrayList<ShotModel>>() {}.type

fun generateRandomId(): Long {
    return Random().nextLong()
}

class ShotJSONStore(private val context: Context) : ShotStore {

    var shots = mutableListOf<ShotModel>()

    init {
        if (exists(context, JSON_FILE)) {
            deserialize()
        }
    }

    override fun findAll(): List<ShotModel> {
        return shots
    }

    override fun create(shot: ShotModel) {
        shot.id = generateRandomId()
        shots.add(shot)
        serialize()
    }


    override fun update(shot: ShotModel) {
        val foundShot: ShotModel? = shots.find { p -> p.id == shot.id }
        if (foundShot != null) {
            foundShot.name = shot.name
            foundShot.description = shot.description
            foundShot.size = shot.size
            foundShot.movement = shot.movement
            serialize()
        }
    }

    override fun delete(shot: ShotModel) {
        shots.remove(shot)
        serialize()
    }

    override fun deleteAll() {
        shots.clear()
        serialize()
    }

    private fun serialize() {
        val jsonString = gsonBuilder.toJson(shots, listType)
        write(context, JSON_FILE, jsonString)
    }

    private fun deserialize() {
        val jsonString = read(context, JSON_FILE)
        shots = gsonBuilder.fromJson(jsonString, listType)
    }
}
