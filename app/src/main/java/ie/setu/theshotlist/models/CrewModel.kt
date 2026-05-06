package ie.setu.theshotlist.models

import android.net.Uri
import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class CrewModel(
    var id: Long = 0,
    var name: String = "",
    var role: String = "",
    var phone: String = "",
    var email: String = ""
) : Parcelable
