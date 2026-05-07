package ie.setu.theshotlist.models

import android.net.Uri
import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class ShotModel(
    var id: Long = 0,
    var name: String = "",
    var description: String = "",
    var size: String = "-",
    var movement: String = "-",
    var cast: MutableList<CastModel> = mutableListOf(),
    var isFilmed: Boolean = false,
    var image: Uri = Uri.EMPTY
) : Parcelable
