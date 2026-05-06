package ie.setu.theshotlist.models

import android.net.Uri
import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class CastModel(
    var id: Long = 0,
    var scriptName: String = "",
    var realName: String = "",
    var age: Int = 0,
    var gender: String = "",
    var heightCm: Int = 0,
    var phone: String = "",
    var email: String = "",
    var image: Uri = Uri.EMPTY
) : Parcelable
