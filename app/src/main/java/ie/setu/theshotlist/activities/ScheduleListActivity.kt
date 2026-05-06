package ie.setu.theshotlist.activities

import android.content.Intent
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import ie.setu.theshotlist.adapters.ScheduleAdapter
import ie.setu.theshotlist.adapters.ScheduleListener
import ie.setu.theshotlist.databinding.ActivityScheduleListBinding
import ie.setu.theshotlist.main.MainApp
import ie.setu.theshotlist.models.ProjectModel
import ie.setu.theshotlist.models.ShootDayModel
import ie.setu.theshotlist.R

class ScheduleListActivity : AppCompatActivity(), ScheduleListener {

    private lateinit var binding: ActivityScheduleListBinding
    private var project = ProjectModel()
    lateinit var app: MainApp

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityScheduleListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        app = application as MainApp

        loadProject()
        setupToolbar()
        setupRecyclerView()

        binding.fab.setOnClickListener {
            val launcherIntent = Intent(this, ShootDaySettingsActivity::class.java)
            launcherIntent.putExtra("project_id", project.id)
            getClickResult.launch(launcherIntent)
        }
    }

    private fun loadProject() {
        if (intent.hasExtra("project_id")) {
            val projectId = intent.getLongExtra("project_id", 0L)
            project = app.projects.findById(projectId)!!
        }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        binding.toolbarTitle.text = getString(R.string.title_activity_schedule)
        binding.toolbarSubtitle.text = project.title
        binding.statBar.text = getString(R.string.label_day_count, project.schedule.size)
    }

    private fun setupRecyclerView() {
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = ScheduleAdapter(project.schedule, this)
    }

    private val getClickResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            project = app.projects.findById(project.id)!!
            setupToolbar()
            setupRecyclerView()
        }

    override fun onShootDayClick(shootDay: ShootDayModel) {
        val launcherIntent = Intent(this, ShootDaySettingsActivity::class.java)
        launcherIntent.putExtra("project_id", project.id)
        launcherIntent.putExtra("shoot_day_edit", shootDay)
        getClickResult.launch(launcherIntent)
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
