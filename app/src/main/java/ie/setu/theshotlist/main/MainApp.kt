package ie.setu.theshotlist.main

import android.app.Application
import ie.setu.theshotlist.models.ShotJSONStore
import ie.setu.theshotlist.models.ShotStore

class MainApp : Application() {

    lateinit var shots: ShotStore

    override fun onCreate() {
        super.onCreate()
        shots = ShotJSONStore(applicationContext)
    }
}
