package ie.setu.theshotlist.activities

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.squareup.picasso.Picasso
import ie.setu.theshotlist.databinding.ActivityProjectDashboardBinding
import ie.setu.theshotlist.main.MainApp
import ie.setu.theshotlist.models.ProjectModel
import ie.setu.theshotlist.R

import ie.setu.theshotlist.helpers.applyProjectTheme
import java.text.SimpleDateFormat
import java.util.Locale

class ProjectDashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProjectDashboardBinding
    private var project = ProjectModel()
    lateinit var app: MainApp

    override fun onCreate(savedInstanceState: Bundle?) {
        app = application as MainApp
        if (intent.hasExtra("project_id")) {
            val projectId = intent.getLongExtra("project_id", 0L)
            project = app.projects.findById(projectId)!!
            applyProjectTheme(this, project)
        }
        
        super.onCreate(savedInstanceState)
        binding = ActivityProjectDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (intent.hasExtra("project_id")) {
            updateUI()
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        binding.cardScenes.setOnClickListener {
            val launcherIntent = Intent(this, SceneListActivity::class.java)
            launcherIntent.putExtra("project_id", project.id)
            getClickResult.launch(launcherIntent)
        }

        binding.cardLocations.setOnClickListener {
            val launcherIntent = Intent(this, LocationListActivity::class.java)
            launcherIntent.putExtra("project_id", project.id)
            getClickResult.launch(launcherIntent)
        }

        binding.cardCast.setOnClickListener {
            val launcherIntent = Intent(this, CastListActivity::class.java)
            launcherIntent.putExtra("project_id", project.id)
            getClickResult.launch(launcherIntent)
        }

        binding.cardCrew.setOnClickListener {
            val launcherIntent = Intent(this, CrewListActivity::class.java)
            launcherIntent.putExtra("project_id", project.id)
            getClickResult.launch(launcherIntent)
        }

        binding.cardSchedule.setOnClickListener {
            val launcherIntent = Intent(this, ScheduleListActivity::class.java)
            launcherIntent.putExtra("project_id", project.id)
            getClickResult.launch(launcherIntent)
        }

        binding.btnEditProject.setOnClickListener {
            val launcherIntent = Intent(this, ProjectActivity::class.java)
            launcherIntent.putExtra("project_edit", project)
            launcherIntent.putExtra("edit_mode", true)
            getClickResult.launch(launcherIntent)
        }
    }

    private fun updateUI() {
        binding.projectTitle.text = project.title.uppercase()
        binding.projectDescription.text = project.description
        binding.sceneCount.text = project.scenes.size.toString()
        binding.locationCount.text = project.locations.size.toString()
        binding.castCount.text = project.cast.size.toString()
        binding.crewCount.text = project.crew.size.toString()
        binding.scheduleCount.text = getString(R.string.label_day_count, project.schedule.size)

        if (project.schedule.isNotEmpty()) {
            val nextDay = project.schedule.find { it.date.after(java.util.Date()) } ?: project.schedule.first()
            val dayNum = project.schedule.indexOf(nextDay) + 1
            val sdf = SimpleDateFormat("dd MMM", Locale.getDefault())
            binding.nextShootDay.text = getString(R.string.label_next_shoot_day, dayNum, sdf.format(nextDay.date).uppercase())
            binding.nextShootDay.visibility = android.view.View.VISIBLE
        } else {
            binding.nextShootDay.visibility = android.view.View.GONE
        }

        if (project.image != Uri.EMPTY) {
            Picasso.get()
                .load(project.image)
                .placeholder(R.drawable.ic_shot_placeholder)
                .into(binding.projectImage)
        } else {
            binding.projectImage.setImageResource(R.drawable.ic_shot_placeholder)
        }
    }

    private val getClickResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            // updateUI will be called in onResume
        }

    override fun onResume() {
        super.onResume()
        // Refresh project data and check if theme needs update
        val updatedProject = app.projects.findById(project.id)
        if (updatedProject != null) {
            project = updatedProject
            if (ie.setu.theshotlist.helpers.isThemeChanged(this, project)) {
                recreate()
            } else {
                updateUI()
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
