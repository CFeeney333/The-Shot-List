package ie.setu.theshotlist.activities

import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import ie.setu.theshotlist.R
import ie.setu.theshotlist.adapters.DailyScheduleAdapter
import ie.setu.theshotlist.adapters.DailyScheduleListener
import ie.setu.theshotlist.databinding.ActivityShootDayBinding
import ie.setu.theshotlist.databinding.DialogAddBreakBinding
import ie.setu.theshotlist.main.MainApp
import ie.setu.theshotlist.models.ProjectModel
import ie.setu.theshotlist.models.ScheduleItemModel
import ie.setu.theshotlist.models.ScheduleItemType
import ie.setu.theshotlist.models.ShootDayModel
import java.text.SimpleDateFormat
import java.util.*

class ShootDayActivity : AppCompatActivity(), DailyScheduleListener {

    private lateinit var binding: ActivityShootDayBinding
    private var project = ProjectModel()
    private var shootDay = ShootDayModel()
    lateinit var app: MainApp
    private val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityShootDayBinding.inflate(layoutInflater)
        setContentView(binding.root)

        app = application as MainApp

        if (intent.hasExtra("project_id")) {
            val projectId = intent.getLongExtra("project_id", 0L)
            project = app.projects.findById(projectId)!!
        }

        if (intent.hasExtra("shoot_day")) {
            shootDay = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra("shoot_day", ShootDayModel::class.java)!!
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra("shoot_day")!!
            }
            // Ensure we are working with the latest data from the store
            shootDay = project.schedule.find { it.id == shootDay.id } ?: shootDay
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        setupRecyclerView()
        updateUI()

        binding.fab.setOnClickListener {
            showAddMenu()
        }
    }

    private fun updateUI() {
        val allDays = project.schedule
        val dayNumber = allDays.indexOfFirst { it.id == shootDay.id } + 1
        
        binding.toolbarTitle.text = getString(R.string.label_day_num, dayNumber)
        binding.toolbarSubtitle.text = sdf.format(shootDay.date).uppercase()
        
        (binding.recyclerView.adapter as? DailyScheduleAdapter)?.refresh()
    }

    private fun setupRecyclerView() {
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = DailyScheduleAdapter(project, getItemsForDay(), this)
    }

    private fun getItemsForDay() = project.scheduledItems.filter { it.shootDayId == shootDay.id }

    private fun showAddMenu() {
        val options = arrayOf("Add Scenes/Shots", "Add Break")
        MaterialAlertDialogBuilder(this)
            .setTitle("Add to Schedule")
            .setItems(options) { _, which ->
                if (which == 0) showScenePicker() else showBreakDialog()
            }
            .show()
    }

    private fun showScenePicker() {
        val dialog = ScenePickerDialog(project) { selected ->
            selected.forEach { (sceneId, shotIds) ->
                shotIds.forEach { shotId ->
                    val newItem = ScheduleItemModel(
                        id = System.currentTimeMillis() + shotId,
                        shootDayId = shootDay.id,
                        type = ScheduleItemType.SCENE,
                        sceneId = sceneId,
                        shotId = shotId
                    )
                    project.scheduledItems.add(newItem)
                }
            }
            app.projects.update(project)
            setupRecyclerView()
            updateUI()
        }
        dialog.show(supportFragmentManager, ScenePickerDialog.TAG)
    }

    private fun showBreakDialog() {
        val dialogBinding = DialogAddBreakBinding.inflate(layoutInflater)
        MaterialAlertDialogBuilder(this)
            .setTitle("Add Break")
            .setView(dialogBinding.root)
            .setPositiveButton("Add") { _, _ ->
                val title = dialogBinding.editTitle.text.toString()
                val duration = dialogBinding.editDuration.text.toString().toIntOrNull() ?: 30
                val newItem = ScheduleItemModel(
                    id = System.currentTimeMillis(),
                    shootDayId = shootDay.id,
                    type = ScheduleItemType.BREAK,
                    title = title,
                    durationMinutes = duration
                )
                project.scheduledItems.add(newItem)
                app.projects.update(project)
                setupRecyclerView()
                updateUI()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onSceneClick(item: ScheduleItemModel) {
        item.isExpanded = !item.isExpanded
        updateUI()
    }

    override fun onShotToggle(shotId: Long, isDone: Boolean) {
        // Completion tracking will be added later
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
