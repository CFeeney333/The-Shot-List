package ie.setu.theshotlist.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class SceneModel(
    var id: Long = 0,
    var number: Int = 0,
    var name: String = "",
    var description: String = "",
    var location: String = "",
    var environment: String = "",
    var timeOfDay: String = "",
    var cast: List<String> = emptyList(),
    var shots: MutableList<ShotModel> = mutableListOf()
) : Parcelable
