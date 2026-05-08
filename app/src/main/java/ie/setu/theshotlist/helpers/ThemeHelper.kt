package ie.setu.theshotlist.helpers

import android.app.Activity
import android.util.TypedValue
import ie.setu.theshotlist.R
import ie.setu.theshotlist.models.ProjectModel

fun applyProjectTheme(activity: Activity, project: ProjectModel?) {
    val theme = getThemeForProject(project)
    activity.setTheme(theme)
}

fun getThemeForProject(project: ProjectModel?): Int {
    return when (project?.accentColor) {
        "Grey" -> R.style.Theme_ShotList_Grey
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
        "Yellow" -> R.style.Theme_ShotList_Yellow
        else -> R.style.Theme_ShotList_Grey
    }
}

fun isThemeChanged(activity: Activity, project: ProjectModel?): Boolean {
    val typedValue = TypedValue()
    // Resolve the current projectAccentColor from the activity's theme
    val resolved = activity.theme.resolveAttribute(R.attr.projectAccentColor, typedValue, true)
    if (!resolved) return false
    
    val currentAccentColorInt = typedValue.data
    val expectedAccentColorInt = activity.getColor(getProjectAccentColor(project?.accentColor ?: "Grey"))
    
    return currentAccentColorInt != expectedAccentColorInt
}

fun getProjectAccentColor(accentColorName: String): Int {
    return when (accentColorName) {
        "Grey" -> R.color.project_grey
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
        "Yellow" -> R.color.project_yellow
        else -> R.color.project_grey
    }
}
