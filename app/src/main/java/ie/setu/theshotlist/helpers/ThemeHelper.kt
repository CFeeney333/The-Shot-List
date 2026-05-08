package ie.setu.theshotlist.helpers

import android.app.Activity
import ie.setu.theshotlist.R
import ie.setu.theshotlist.models.ProjectModel

fun applyProjectTheme(activity: Activity, project: ProjectModel?) {
    val theme = when (project?.accentColor) {
        "Blue" -> R.style.Theme_ShotList_Blue
        "Mint" -> R.style.Theme_ShotList_Mint
        "Purple" -> R.style.Theme_ShotList_Purple
        "Peach" -> R.style.Theme_ShotList_Peach
        "Teal" -> R.style.Theme_ShotList_Teal
        "Rose" -> R.style.Theme_ShotList_Rose
        "Periwinkle" -> R.style.Theme_ShotList_Periwinkle
        "Sage" -> R.style.Theme_ShotList_Sage
        "Coral" -> R.style.Theme_ShotList_Coral
        "Cyan" -> R.style.Theme_ShotList_Cyan
        else -> R.style.Theme_ShotList_Yellow
    }
    activity.setTheme(theme)
}

fun getProjectAccentColor(accentColorName: String): Int {
    return when (accentColorName) {
        "Blue" -> R.color.project_blue
        "Mint" -> R.color.project_mint
        "Purple" -> R.color.project_purple
        "Peach" -> R.color.project_peach
        "Teal" -> R.color.project_teal
        "Rose" -> R.color.project_rose
        "Periwinkle" -> R.color.project_periwinkle
        "Sage" -> R.color.project_sage
        "Coral" -> R.color.project_coral
        "Cyan" -> R.color.project_cyan
        else -> R.color.project_yellow
    }
}
