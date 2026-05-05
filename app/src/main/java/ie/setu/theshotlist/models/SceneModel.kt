package ie.setu.theshotlist.models

import android.net.Uri
import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class SceneModel(
    var id: Long = 0,
    var number: Int = 0,
    var description: String = "",
    var location: LocationModel = LocationModel(),
    var environment: String = "",
    var timeOfDay: String = "",
    var cast: List<String> = emptyList(),
    var shots: MutableList<ShotModel> = mutableListOf(),
    var image: Uri = Uri.EMPTY
) : Parcelable
