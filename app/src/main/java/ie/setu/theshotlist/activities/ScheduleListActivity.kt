package ie.setu.theshotlist.activities

import android.content.Intent
import android.os.Bundle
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

        if (intent.hasExtra("project_id")) {
            val projectId = intent.getLongExtra("project_id", 0L)
            project = app.projects.findById(projectId)!!
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        binding.toolbarTitle.text = getString(R.string.title_activity_schedule)
        binding.toolbarSubtitle.text = project.title
        binding.statBar.text = getString(R.string.label_day_count, project.schedule.size)

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = ScheduleAdapter(project.schedule, this)

        binding.fab.setOnClickListener {
            val launcherIntent = Intent(this, ShootDayActivity::class.java)
            launcherIntent.putExtra("project_id", project.id)
            startActivity(launcherIntent)
        }
    }

    override fun onShootDayClick(shootDay: ShootDayModel) {
        val launcherIntent = Intent(this, ShootDayActivity::class.java)
        launcherIntent.putExtra("project_id", project.id)
        launcherIntent.putExtra("shoot_day_edit", shootDay)
        startActivity(launcherIntent)
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
