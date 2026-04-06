package ie.setu.theshotlist.main

import android.app.Application
import ie.setu.theshotlist.models.SceneJSONStore
import ie.setu.theshotlist.models.SceneStore

class MainApp : Application() {

    lateinit var scenes: SceneStore

    override fun onCreate() {
        super.onCreate()
        scenes = SceneJSONStore(applicationContext)
    }
}
