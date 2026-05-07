package ie.setu.theshotlist.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import java.util.Date

@Parcelize
data class ShootDayModel(
    var id: Long = 0,
    var date: Date = Date(),
    var callTime: String = "08:00"
) : Parcelable

@Parcelize
data class ScheduleItemModel(
    var id: Long = 0,
    var shootDayId: Long = 0,
    var type: ScheduleItemType = ScheduleItemType.SCENE,
    var sceneId: Long? = null,
    var selectedShotIds: MutableList<Long> = mutableListOf(),
    var title: String = "", // For breaks like "LUNCH"
    var durationMinutes: Int = 30,
    var isExpanded: Boolean = false
) : Parcelable

enum class ScheduleItemType {
    SCENE, BREAK
}
