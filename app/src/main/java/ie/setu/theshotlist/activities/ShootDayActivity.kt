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
            showAddMenu()
        }
        
        setupRecyclerView()
    }

    private fun showAddMenu() {
        val options = arrayOf(
            getString(R.string.option_add_scene),
            getString(R.string.option_add_shot),
            getString(R.string.option_add_break),
            getString(R.string.option_add_move)
        )

        com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
            .setTitle(R.string.title_add_to_schedule)
            .setItems(options) { _, which ->
                when (which) {
                    0 -> showScenePicker()
                    1 -> showShotPicker()
                    2 -> showBreakDialog(ScheduleItemType.BREAK)
                    3 -> showBreakDialog(ScheduleItemType.MOVE)
                }
            }
            .show()
    }

    private fun showScenePicker() {
        val scenes = project.scenes.map { "Scene ${it.number}: ${it.location.name}" }.toTypedArray()
        com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
            .setTitle(R.string.title_select_scene)
            .setItems(scenes) { _, which ->
                val selectedScene = project.scenes[which]
                
                com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                    .setTitle("Include all shots?")
                    .setMessage("Would you like to automatically add all shots from Scene ${selectedScene.number} to the schedule?")
                    .setPositiveButton("Yes, include all") { _, _ ->
                        addItemToSchedule(ScheduleItemType.SCENE, sceneId = selectedScene.id, includeShots = true)
                    }
                    .setNegativeButton("No, just header") { _, _ ->
                        addItemToSchedule(ScheduleItemType.SCENE, sceneId = selectedScene.id, includeShots = false)
                    }
                    .show()
            }
            .show()
    }

    private fun showShotPicker() {
        val allShots = project.scenes.flatMap { s -> s.shots.map { it to s } }
        val shotLabels = allShots.map { (shot, scene) -> "Scene ${scene.number} - Shot ${shot.name}" }.toTypedArray()
        
        com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
            .setTitle(R.string.title_select_shot)
            .setItems(shotLabels) { _, which ->
                val (selectedShot, selectedScene) = allShots[which]
                addItemToSchedule(ScheduleItemType.SHOT, sceneId = selectedScene.id, shotId = selectedShot.id)
            }
            .show()
    }

    private fun showBreakDialog(type: ScheduleItemType) {
        val dialogBinding = ie.setu.theshotlist.databinding.DialogAddBreakBinding.inflate(layoutInflater)
        val title = if (type == ScheduleItemType.BREAK) getString(R.string.option_add_break) else getString(R.string.option_add_move)
        
        dialogBinding.titleLayout.hint = if (type == ScheduleItemType.BREAK) getString(R.string.hint_break_title) else getString(R.string.hint_move_title)

        com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
            .setTitle(title)
            .setView(dialogBinding.root)
            .setPositiveButton(R.string.button_add_item) { _, _ ->
                val itemTitle = dialogBinding.editTitle.text.toString()
                val duration = dialogBinding.editDuration.text.toString().toIntOrNull() ?: 30
                addItemToSchedule(type, title = itemTitle, duration = duration)
            }
            .setNegativeButton(R.string.dialog_negative_cancel, null)
            .show()
    }

    private fun addItemToSchedule(
        type: ScheduleItemType,
        sceneId: Long? = null,
        shotId: Long? = null,
        title: String = "",
        duration: Int = 30,
        includeShots: Boolean = false
    ) {
        if (type == ScheduleItemType.SCENE && sceneId != null) {
            // Add Scene Header
            val sceneHeader = ScheduleItemModel(
                id = System.currentTimeMillis(),
                type = ScheduleItemType.SCENE,
                sceneId = sceneId,
                durationMinutes = duration,
                startTime = "TBD"
            )
            shootDay.items.add(sceneHeader)

            // Automatically add all shots from this scene
            if (includeShots) {
                val scene = project.scenes.find { it.id == sceneId }
                scene?.shots?.forEachIndexed { index, shot ->
                    shootDay.items.add(
                        ScheduleItemModel(
                            id = System.currentTimeMillis() + index + 1,
                            type = ScheduleItemType.SHOT,
                            sceneId = sceneId,
                            shotId = shot.id,
                            durationMinutes = 20, // Default duration per shot
                            startTime = "TBD"
                        )
                    )
                }
            }
        } else {
            val newItem = ScheduleItemModel(
                id = System.currentTimeMillis(),
                type = type,
                sceneId = sceneId,
                shotId = shotId,
                title = title,
                durationMinutes = duration,
                startTime = "TBD"
            )
            shootDay.items.add(newItem)
        }

        app.projects.update(project)
        setupRecyclerView() // Refresh list
        updateUI()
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

    override fun onScheduleItemLongClick(item: ScheduleItemModel) {
        com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
            .setTitle("Remove Item?")
            .setMessage("Are you sure you want to remove this from the schedule?")
            .setPositiveButton("Remove") { _, _ ->
                shootDay.items.remove(item)
                app.projects.update(project)
                setupRecyclerView()
                updateUI()
            }
            .setNegativeButton(R.string.dialog_negative_cancel, null)
            .show()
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
