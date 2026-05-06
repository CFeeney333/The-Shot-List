package ie.setu.theshotlist.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import java.util.Date

@Parcelize
data class ShootDayModel(
    var id: Long = 0,
    var date: Date = Date(),
    var callTime: String = "08:00",
    var location: LocationModel? = null,
    var items: MutableList<ScheduleItemModel> = mutableListOf()
) : Parcelable

@Parcelize
data class ScheduleItemModel(
    var id: Long = 0,
    var type: ScheduleItemType = ScheduleItemType.SCENE,
    var sceneId: Long? = null,
    var shotId: Long? = null,
    var title: String = "", // For breaks or specific notes
    var durationMinutes: Int = 30,
    var startTime: String = "",
    var isCompleted: Boolean = false
) : Parcelable

enum class ScheduleItemType {
    SCENE, SHOT, BREAK, MOVE
}
