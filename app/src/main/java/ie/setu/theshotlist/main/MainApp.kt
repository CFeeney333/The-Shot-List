package ie.setu.theshotlist.main

import android.app.Application
import ie.setu.theshotlist.models.*

class MainApp : Application() {

    lateinit var projects: ProjectStore

    override fun onCreate() {
        super.onCreate()
        projects = ProjectJSONStore(applicationContext)
    }
}
