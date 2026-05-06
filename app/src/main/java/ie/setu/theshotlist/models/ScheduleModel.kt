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
    var shotIds: MutableList<Long> = mutableListOf(),
    var title: String = "", // For breaks like "Lunch"
    var durationMinutes: Int = 60,
    var startTime: String = ""
) : Parcelable

enum class ScheduleItemType {
    SCENE, SHOT, BREAK, MOVE
}
