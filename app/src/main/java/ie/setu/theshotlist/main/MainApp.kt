package ie.setu.theshotlist.main

import android.app.Application
import ie.setu.theshotlist.models.ShotMemStore
import ie.setu.theshotlist.models.ShotModel

class MainApp : Application() {

    val shots = ShotMemStore()

    override fun onCreate() {
        super.onCreate()
        shots.create(ShotModel(1234L, "1A", "Establishing the world", "Extreme Wide", "Drone"))
        shots.create(ShotModel(1245L, "1B", "Main character standing on edge of cliff", "Wide", "Drone"))
    }
}