package ie.setu.theshotlist.main

import android.app.Application
import ie.setu.theshotlist.models.ShotJSONStore
import ie.setu.theshotlist.models.ShotModel
import ie.setu.theshotlist.models.ShotStore

class MainApp : Application() {

    lateinit var shots: ShotStore

    override fun onCreate() {
        super.onCreate()
        shots = ShotJSONStore(applicationContext)

        // TODO: remove these dummy shots
/*        if (shots.findAll().isEmpty()) {
            shots.create(ShotModel(name = "Opening Scene", description = "Establishing shot of the city", size = "Extreme Wide Shot", movement = "Static"))
            shots.create(ShotModel(name = "Dialogue A", description = "Close up of the main character", size = "Close Up", movement = "Pan"))
            shots.create(ShotModel(name = "Action Sequence", description = "Fast tracking shot of the car chase", size = "Medium Shot", movement = "Tracking"))
        }*/
    }
}
