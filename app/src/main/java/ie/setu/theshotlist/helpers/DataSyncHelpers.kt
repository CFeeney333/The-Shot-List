package ie.setu.theshotlist.helpers

import ie.setu.theshotlist.models.CastModel
import ie.setu.theshotlist.models.LocationModel
import ie.setu.theshotlist.models.ProjectModel

fun syncCastUpdates(project: ProjectModel, updatedCast: CastModel) {
    project.scenes.forEach { scene ->
        scene.shots.forEach { shot ->
            val index = shot.cast.indexOfFirst { it.id == updatedCast.id }
            if (index != -1) {
                shot.cast[index] = updatedCast.copy()
            }
        }
    }
}

fun syncLocationUpdates(project: ProjectModel, updatedLocation: LocationModel) {
    project.scenes.forEach { scene ->
        if (scene.location.id == updatedLocation.id) {
            scene.location = updatedLocation.copy()
        }
    }
}
