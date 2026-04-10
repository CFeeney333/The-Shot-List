package ie.setu.theshotlist.main

import android.app.Application
import ie.setu.theshotlist.models.ProjectJSONStore
import ie.setu.theshotlist.models.ProjectStore

class MainApp : Application() {

    lateinit var projects: ProjectStore

    override fun onCreate() {
        super.onCreate()
        projects = ProjectJSONStore(applicationContext)
    }
}
