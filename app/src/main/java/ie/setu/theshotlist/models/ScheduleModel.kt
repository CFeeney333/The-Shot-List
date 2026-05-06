package ie.setu.theshotlist.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import java.util.Date

@Parcelize
data class ShootDayModel(
    var id: Long = 0,
    var date: Date = Date(),
    var callTime: String = "08:00",
    var location: LocationModel? = null
) : Parcelable
