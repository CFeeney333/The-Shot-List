package ie.setu.theshotlist.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class ProjectModel(
    var id: Long = 0,
    var title: String = "",
    var description: String = "",
    var scenes: MutableList<SceneModel> = mutableListOf(),
    var locations: MutableList<LocationModel> = mutableListOf()
) : Parcelable
