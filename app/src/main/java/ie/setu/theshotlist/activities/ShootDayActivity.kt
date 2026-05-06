package ie.setu.theshotlist.activities

import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import ie.setu.theshotlist.R
import ie.setu.theshotlist.adapters.ScheduleItemAdapter
import ie.setu.theshotlist.adapters.ScheduleItemListener
import ie.setu.theshotlist.databinding.ActivityShootDayBinding
import ie.setu.theshotlist.main.MainApp
import ie.setu.theshotlist.models.ProjectModel
import ie.setu.theshotlist.models.ShootDayModel
import ie.setu.theshotlist.models.SceneModel
import ie.setu.theshotlist.models.ScheduleItemModel
import ie.setu.theshotlist.models.ScheduleItemType
import java.text.SimpleDateFormat
import java.util.*

class ShootDayActivity : AppCompatActivity(), ScheduleItemListener {

    private lateinit var binding: ActivityShootDayBinding
    private var project = ProjectModel()
    private var shootDay = ShootDayModel()
    private var selectedSceneItem: ScheduleItemModel? = null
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
        val menuOptions = mutableListOf<String>()
        
        // Context-aware option
        selectedSceneItem?.let { item ->
            val scene = project.scenes.find { it.id == item.sceneId }
            scene?.let {
                menuOptions.add("Add Shots for Scene ${it.number}")
            }
        }

        menuOptions.addAll(listOf(
            getString(R.string.option_add_scene),
            getString(R.string.option_add_shot),
            getString(R.string.option_add_break),
            getString(R.string.option_add_move)
        ))

        com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
            .setTitle(R.string.title_add_to_schedule)
            .setItems(menuOptions.toTypedArray()) { _, which ->
                var adjustedWhich = which
                if (selectedSceneItem != null) {
                    if (which == 0) {
                        showShotPickerForScene(selectedSceneItem!!)
                        return@setItems
                    }
                    adjustedWhich--
                }

                when (adjustedWhich) {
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
                showShotMultiPicker(selectedScene)
            }
            .show()
    }

    private fun showShotMultiPicker(scene: SceneModel) {
        val availableShots = scene.shots.filter { !isShotAlreadyScheduled(it.id) }
        
        if (availableShots.isEmpty()) {
            addItemWithShots(scene.id, emptyList())
            return
        }

        val shotLabels = availableShots.map { "Shot ${it.name}: ${it.size}" }.toTypedArray()
        val checkedItems = BooleanArray(availableShots.size) { true } 
        
        com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
            .setTitle("Select Shots for Scene ${scene.number}")
            .setMultiChoiceItems(shotLabels, checkedItems) { _, index, isChecked ->
                checkedItems[index] = isChecked
            }
            .setPositiveButton("Add Scene") { _, _ ->
                val selectedShotIds = availableShots.filterIndexed { index, _ -> checkedItems[index] }.map { it.id }
                addItemWithShots(scene.id, selectedShotIds)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showShotPickerForScene(sceneItem: ScheduleItemModel) {
        val scene = project.scenes.find { it.id == sceneItem.sceneId } ?: return
        
        val availableShots = scene.shots.filter { !isShotAlreadyScheduled(it.id) }
        
        if (availableShots.isEmpty()) {
            Snackbar.make(binding.root, "All shots for this scene are already scheduled", Snackbar.LENGTH_SHORT).show()
            return
        }

        val shotLabels = availableShots.map { "Shot ${it.name}: ${it.size}" }.toTypedArray()
        val checkedItems = BooleanArray(availableShots.size) { false }

        com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
            .setTitle("Add Shots to Scene ${scene.number}")
            .setMultiChoiceItems(shotLabels, checkedItems) { _, index, isChecked ->
                checkedItems[index] = isChecked
            }
            .setPositiveButton("Add Selected") { _, _ ->
                val selectedShotIds = availableShots.filterIndexed { index, _ -> checkedItems[index] }.map { it.id }
                addShotsToExistingScene(sceneItem, selectedShotIds)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun addItemWithShots(sceneId: Long, shotIds: List<Long>) {
        // Add Scene Header
        val sceneHeader = ScheduleItemModel(
            id = System.currentTimeMillis(),
            type = ScheduleItemType.SCENE,
            sceneId = sceneId,
            startTime = "TBD"
        )
        shootDay.items.add(sceneHeader)

        // Add selected shots
        shotIds.forEachIndexed { index, shotId ->
            shootDay.items.add(ScheduleItemModel(
                id = System.currentTimeMillis() + index + 1,
                type = ScheduleItemType.SHOT,
                sceneId = sceneId,
                shotId = shotId,
                startTime = "TBD"
            ))
        }

        app.projects.update(project)
        setupRecyclerView()
        updateUI()
    }

    private fun addShotsToExistingScene(sceneItem: ScheduleItemModel, shotIds: List<Long>) {
        val sceneIndex = shootDay.items.indexOf(sceneItem)
        if (sceneIndex == -1) return

        // Find how many shots are already under this scene to insert at the right place
        var insertIndex = sceneIndex + 1
        while (insertIndex < shootDay.items.size && shootDay.items[insertIndex].type == ScheduleItemType.SHOT && shootDay.items[insertIndex].sceneId == sceneItem.sceneId) {
            insertIndex++
        }

        shotIds.forEachIndexed { index, shotId ->
            shootDay.items.add(insertIndex + index, ScheduleItemModel(
                id = System.currentTimeMillis() + index + 1,
                type = ScheduleItemType.SHOT,
                sceneId = sceneItem.sceneId,
                shotId = shotId,
                startTime = "TBD"
            ))
        }

        app.projects.update(project)
        setupRecyclerView()
        updateUI()
    }

    private fun showShotPicker() {
        val availableShots = project.scenes.flatMap { s -> 
            s.shots.filter { !isShotAlreadyScheduled(it.id) }.map { it to s } 
        }

        if (availableShots.isEmpty()) {
            Snackbar.make(binding.root, "All project shots are already scheduled", Snackbar.LENGTH_SHORT).show()
            return
        }

        val shotLabels = availableShots.map { (shot, scene) -> "Scene ${scene.number} - Shot ${shot.name}" }.toTypedArray()
        
        com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
            .setTitle(R.string.title_select_shot)
            .setItems(shotLabels) { _, which ->
                val (selectedShot, selectedScene) = availableShots[which]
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
        duration: Int = 30
    ) {
        if (type == ScheduleItemType.SHOT && shotId != null && isShotAlreadyScheduled(shotId)) {
            return
        }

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

        app.projects.update(project)
        setupRecyclerView() // Refresh list
        updateUI()
    }

    private fun isShotAlreadyScheduled(shotId: Long): Boolean {
        return project.schedule.any { day -> 
            day.items.any { it.type == ScheduleItemType.SHOT && it.shotId == shotId }
        }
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
        if (item.type == ScheduleItemType.SCENE) {
            // Toggle selection
            if (selectedSceneItem?.id == item.id) {
                selectedSceneItem = null
            } else {
                selectedSceneItem = item
            }
            
            // Update adapter to show highlighting
            val adapter = binding.recyclerView.adapter as? ScheduleItemAdapter
            adapter?.let {
                it.selectedItemId = selectedSceneItem?.id ?: -1L
                it.notifyDataSetChanged()
            }
        } else {
            // If clicking a shot or break, deselect the scene?
            // Or just leave it. Usually, clicking away deselects.
            selectedSceneItem = null
            val adapter = binding.recyclerView.adapter as? ScheduleItemAdapter
            adapter?.let {
                it.selectedItemId = -1L
                it.notifyDataSetChanged()
            }
        }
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
