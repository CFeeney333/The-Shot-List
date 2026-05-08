package ie.setu.theshotlist.models

import android.net.Uri
import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class ProjectModel(
    var id: Long = 0,
    var title: String = "",
    var description: String = "",
    var scenes: MutableList<SceneModel> = mutableListOf(),
    var locations: MutableList<LocationModel> = mutableListOf(),
    var cast: MutableList<CastModel> = mutableListOf(),
    var crew: MutableList<CrewModel> = mutableListOf(),
    var schedule: MutableList<ShootDayModel> = mutableListOf(),
    var scheduledItems: MutableList<ScheduleItemModel> = mutableListOf(),
    var image: Uri = Uri.EMPTY,
    var lastOpened: Long = 0,
    var accentColor: String = "Yellow"
) : Parcelable
