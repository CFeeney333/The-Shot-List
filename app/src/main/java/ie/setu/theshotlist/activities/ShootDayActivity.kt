package ie.setu.theshotlist.activities

import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import ie.setu.theshotlist.R
import ie.setu.theshotlist.adapters.ScheduleItemAdapter
import ie.setu.theshotlist.adapters.ScheduleItemListener
import ie.setu.theshotlist.databinding.ActivityShootDayBinding
import ie.setu.theshotlist.main.MainApp
import ie.setu.theshotlist.models.ProjectModel
import ie.setu.theshotlist.models.ShootDayModel
import ie.setu.theshotlist.models.ScheduleItemModel
import ie.setu.theshotlist.models.ScheduleItemType
import java.text.SimpleDateFormat
import java.util.*

class ShootDayActivity : AppCompatActivity(), ScheduleItemListener {

    private lateinit var binding: ActivityShootDayBinding
    private var project = ProjectModel()
    private var shootDay = ShootDayModel()
    lateinit var app: MainApp
    private val sdf = SimpleDateFormat("dd MMM", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityShootDayBinding.inflate(layoutInflater)
        setContentView(binding.root)

        app = application as MainApp

        if (intent.hasExtra("project_id")) {
            val projectId = intent.getLongExtra("project_id", 0L)
            project = app.projects.findById(projectId)!!
        }

        if (intent.hasExtra("shoot_day_edit")) {
            shootDay = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra("shoot_day_edit", ShootDayModel::class.java)!!
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra("shoot_day_edit")!!
            }
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        updateUI()

        binding.btnEditDay.setOnClickListener {
            val launcherIntent = Intent(this, ShootDaySettingsActivity::class.java)
            launcherIntent.putExtra("project_id", project.id)
            launcherIntent.putExtra("shoot_day_edit", shootDay)
            getSettingsResult.launch(launcherIntent)
        }

        binding.fab.setOnClickListener {
            // Add Schedule Item Logic (Scene/Break etc)
        }
        
        setupRecyclerView()
    }

    private fun updateUI() {
        val allShootDays = project.schedule
        val dayIndex = allShootDays.indexOfFirst { it.id == shootDay.id }
        binding.toolbarTitle.text = getString(R.string.label_day_num, dayIndex + 1)
        binding.toolbarSubtitle.text = shootDay.location?.name?.uppercase() ?: getString(R.string.label_no_location)
        
        val sceneCount = shootDay.items.count { it.type == ScheduleItemType.SCENE }
        binding.dayInfo.text = getString(R.string.label_day_info_strip, 
            sdf.format(shootDay.date).uppercase(), 
            shootDay.callTime, 
            sceneCount)
    }

    private fun setupRecyclerView() {
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = ScheduleItemAdapter(shootDay.items, project, this)
    }

    override fun onScheduleItemClick(item: ScheduleItemModel) {
        // Handle click on schedule item (e.g. edit details)
    }

    override fun onScheduleItemToggleComplete(item: ScheduleItemModel, isCompleted: Boolean) {
        item.isCompleted = isCompleted
        app.projects.update(project)
        updateUI()
    }

    private val getSettingsResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            if (it.resultCode == RESULT_OK) {
                project = app.projects.findById(project.id)!!
                shootDay = project.schedule.find { it.id == shootDay.id }!!
                updateUI()
            }
        }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
