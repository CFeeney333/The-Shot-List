package ie.setu.theshotlist.activities

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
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
    private var currentDayItems = mutableListOf<ScheduleItemModel>()
    lateinit var app: MainApp
    private val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    private lateinit var itemTouchHelper: ItemTouchHelper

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

        initRecyclerView()
        updateUI()

        binding.fab.setOnClickListener {
            showAddMenu()
        }
    }

    private fun updateUI() {
        // Refresh shootDay reference from project in case it was edited
        shootDay = project.schedule.find { it.id == shootDay.id } ?: shootDay

        updateToolbarText()
        
        currentDayItems.clear()
        currentDayItems.addAll(project.scheduledItems.filter { it.shootDayId == shootDay.id })
        (binding.recyclerView.adapter as? DailyScheduleAdapter)?.refresh()
    }

    private fun initRecyclerView() {
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        currentDayItems = project.scheduledItems.filter { it.shootDayId == shootDay.id }.toMutableList()
        binding.recyclerView.adapter = DailyScheduleAdapter(project, currentDayItems, shootDay.callTime, this)

        itemTouchHelper = ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(
            ItemTouchHelper.UP or ItemTouchHelper.DOWN, 0
        ) {
            override fun isLongPressDragEnabled(): Boolean = false

            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                val fromPos = viewHolder.bindingAdapterPosition
                val toPos = target.bindingAdapterPosition
                return (recyclerView.adapter as DailyScheduleAdapter).onItemMove(fromPos, toPos)
            }

            override fun onSelectedChanged(viewHolder: RecyclerView.ViewHolder?, actionState: Int) {
                super.onSelectedChanged(viewHolder, actionState)
                if (actionState == ItemTouchHelper.ACTION_STATE_DRAG) {
                    val pos = viewHolder?.bindingAdapterPosition ?: -1
                    val id = if (pos != -1) binding.recyclerView.adapter?.getItemId(pos) else null
                    (binding.recyclerView.adapter as? DailyScheduleAdapter)?.onDragStart(id)
                }
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {}

            override fun clearView(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder) {
                super.clearView(recyclerView, viewHolder)
                (binding.recyclerView.adapter as? DailyScheduleAdapter)?.onDragEnd()
                syncChanges()
            }
        })
        itemTouchHelper.attachToRecyclerView(binding.recyclerView)
    }

    private fun syncChanges() {
        // 1. Find the index where this day's items start in the master list
        // This assumes they are contiguous. If not, we remove and re-add.
        project.scheduledItems.removeAll { it.shootDayId == shootDay.id }
        project.scheduledItems.addAll(currentDayItems)
        app.projects.update(project)
    }

    private fun getItemsForDay() = currentDayItems

    private fun showAddMenu() {
        val options = arrayOf("Add Scenes/Shots", "Add Break", "Add Note")
        MaterialAlertDialogBuilder(this)
            .setTitle("Add to Schedule")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> showScenePicker()
                    1 -> showBreakDialog()
                    2 -> showNoteDialog()
                }
            }
            .show()
    }

    private fun showNoteDialog() {
        val dialogBinding = DialogAddBreakBinding.inflate(layoutInflater)
        dialogBinding.editTitle.hint = "Note Content"
        dialogBinding.durationLayout.visibility = View.GONE
        
        MaterialAlertDialogBuilder(this)
            .setTitle("Add Note")
            .setView(dialogBinding.root)
            .setPositiveButton("Add") { _, _ ->
                val title = dialogBinding.editTitle.text.toString()
                val newItem = ScheduleItemModel(
                    id = System.currentTimeMillis(),
                    shootDayId = shootDay.id,
                    type = ScheduleItemType.NOTE,
                    title = title,
                    durationMinutes = 0
                )
                project.scheduledItems.add(newItem)
                app.projects.update(project)
                updateUI()
            }
            .setNegativeButton("Cancel", null)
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
                updateUI()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onSceneClick(item: ScheduleItemModel) {
        invalidateOptionsMenu()
    }

    override fun onShotClick(item: ScheduleItemModel) {
        val launcherIntent = Intent(this, ScheduleItemActivity::class.java)
        launcherIntent.putExtra("project_id", project.id)
        launcherIntent.putExtra("schedule_item", item)
        getDetailsResult.launch(launcherIntent)
    }

    override fun onBreakClick(item: ScheduleItemModel) {
        val launcherIntent = Intent(this, ScheduleItemActivity::class.java)
        launcherIntent.putExtra("project_id", project.id)
        launcherIntent.putExtra("schedule_item", item)
        getDetailsResult.launch(launcherIntent)
    }

    private val getDetailsResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            if (it.resultCode == RESULT_OK) {
                // Refresh project and list
                project = app.projects.findById(project.id)!!
                updateUI()
            }
        }

    override fun onItemLongClick(item: ScheduleItemModel, isBlock: Boolean) {
        val adapter = binding.recyclerView.adapter as? DailyScheduleAdapter ?: return
        
        if (!adapter.isSelectionMode) {
            adapter.isSelectionMode = true
        }
        
        if (isBlock) {
            adapter.toggleBlockSelection(item.id)
        } else {
            adapter.toggleSelection(item.id)
        }
        
        // Only exit if the user explicitly cleared everything
        if (adapter.selectedItemIds.isEmpty()) {
            adapter.isSelectionMode = false
        }
        
        invalidateOptionsMenu()
    }

    override fun onShotToggle(shotId: Long, isDone: Boolean) {
        // Find the shot in the project model and update it
        project.scenes.forEach { scene ->
            val shot = scene.shots.find { it.id == shotId }
            if (shot != null) {
                shot.isFilmed = isDone
            }
        }
        app.projects.update(project)
        updateUI()
    }

    override fun onStartDrag(viewHolder: RecyclerView.ViewHolder) {
        itemTouchHelper.startDrag(viewHolder)
    }

    override fun onSupportNavigateUp(): Boolean {
        val adapter = binding.recyclerView.adapter as? DailyScheduleAdapter
        if (adapter != null && adapter.isSelectionMode) {
            adapter.clearSelection()
            invalidateOptionsMenu()
            return true
        }
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_shoot_day, menu)
        return true
    }

    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        val editDay = menu.findItem(R.id.item_edit_day)
        val toggleExpand = menu.findItem(R.id.item_toggle_expand)
        val selectAll = menu.findItem(R.id.item_select_all)
        val delete = menu.findItem(R.id.item_delete)
        val move = menu.findItem(R.id.item_move)
        
        val adapter = binding.recyclerView.adapter as? DailyScheduleAdapter
        
        if (adapter != null) {
            if (adapter.isSelectionMode) {
                editDay.isVisible = false
                toggleExpand.isVisible = false
                selectAll.isVisible = true
                delete.isVisible = adapter.selectedItemIds.isNotEmpty()
                move.isVisible = adapter.selectedItemIds.isNotEmpty()
                
                if (adapter.selectedItemIds.size == currentDayItems.size) {
                    selectAll.setIcon(R.drawable.ic_deselect_all)
                    selectAll.title = "Deselect All"
                } else {
                    selectAll.setIcon(R.drawable.ic_select_all)
                    selectAll.title = "Select All"
                }
                
                binding.toolbarTitle.text = getString(R.string.label_selected_count, adapter.selectedItemIds.size)
                binding.toolbarSubtitle.text = ""
                binding.infoStrip.visibility = View.GONE
                binding.fab.hide()
            } else {
                editDay.isVisible = true
                toggleExpand.isVisible = true
                selectAll.isVisible = false
                delete.isVisible = false
                
                binding.infoStrip.visibility = View.VISIBLE
                if (adapter.isAllExpanded()) {
                    toggleExpand.setIcon(R.drawable.ic_collapse_all)
                    toggleExpand.title = "Collapse All"
                } else {
                    toggleExpand.setIcon(R.drawable.ic_expand_all)
                    toggleExpand.title = "Expand All"
                }
                updateToolbarText()
                binding.fab.show()
            }
        }
        return super.onPrepareOptionsMenu(menu)
    }

    private fun updateToolbarText() {
        val allDays = project.schedule
        val dayNumber = allDays.indexOfFirst { it.id == shootDay.id } + 1
        binding.toolbarTitle.text = getString(R.string.label_day_num, dayNumber)
        binding.toolbarSubtitle.text = sdf.format(shootDay.date).uppercase()

        binding.dayCallTime.text = getString(R.string.label_call_time, shootDay.callTime)

        val dayItems = project.scheduledItems.filter { it.shootDayId == shootDay.id }
        val sceneCount = dayItems.filter { it.type == ScheduleItemType.SCENE }.map { it.sceneId }.distinct().size
        val shotCount = dayItems.count { it.type == ScheduleItemType.SCENE && it.shotId != null }
        binding.dayStats.text = getString(R.string.label_schedule_stats, sceneCount, shotCount)
        
        val totalMinutes = dayItems.sumOf { it.durationMinutes }
        val wrapTime = addMinutesToTime(shootDay.callTime, totalMinutes)
        binding.dayWrapTime.text = getString(R.string.label_wrap_time, wrapTime)
    }

    private fun addMinutesToTime(time: String, minutes: Int): String {
        try {
            val parts = time.split(":")
            if (parts.size != 2) return time
            var h = parts[0].toInt()
            var m = parts[1].toInt()
            
            m += minutes
            h += m / 60
            m %= 60
            h %= 24
            
            return String.format(java.util.Locale.getDefault(), "%02d:%02d", h, m)
        } catch (e: Exception) {
            return time
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        val adapter = binding.recyclerView.adapter as? DailyScheduleAdapter ?: return super.onOptionsItemSelected(item)
        return when (item.itemId) {
            R.id.item_edit_day -> {
                val launcherIntent = Intent(this, ShootDaySettingsActivity::class.java)
                launcherIntent.putExtra("project_id", project.id)
                launcherIntent.putExtra("shoot_day_edit", shootDay)
                getDetailsResult.launch(launcherIntent)
                true
            }
            R.id.item_toggle_expand -> {
                if (adapter.isAllExpanded()) {
                    adapter.collapseAll()
                } else {
                    adapter.expandAll()
                }
                invalidateOptionsMenu()
                true
            }
            R.id.item_select_all -> {
                adapter.selectAll()
                invalidateOptionsMenu()
                true
            }
            R.id.item_delete -> {
                val count = adapter.selectedItemIds.size
                MaterialAlertDialogBuilder(this)
                    .setTitle("Delete Items")
                    .setMessage("Are you sure you want to delete $count selected items from the schedule?")
                    .setPositiveButton("Delete") { _, _ ->
                        currentDayItems.removeAll { adapter.selectedItemIds.contains(it.id) }
                        adapter.clearSelection()
                        syncChanges()
                        updateUI()
                        invalidateOptionsMenu()
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
                true
            }
            R.id.item_move -> {
                showDayPickerDialog()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun showDayPickerDialog() {
        val adapter = binding.recyclerView.adapter as? DailyScheduleAdapter ?: return
        val selectedIds = adapter.selectedItemIds.toList()
        if (selectedIds.isEmpty()) return

        val otherDays = project.schedule.filter { it.id != shootDay.id }
        if (otherDays.isEmpty()) {
            Snackbar.make(binding.root, "No other shoot days available", Snackbar.LENGTH_LONG).show()
            return
        }

        val dayStrings = otherDays.map { day ->
            val dayNumber = project.schedule.indexOf(day) + 1
            "Day $dayNumber - ${sdf.format(day.date)}"
        }.toTypedArray()

        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.title_select_day)
            .setItems(dayStrings) { _, which ->
                val targetDay = otherDays[which]
                moveItemsToDay(selectedIds, targetDay)
            }
            .setNegativeButton(R.string.dialog_negative_cancel, null)
            .show()
    }

    private fun moveItemsToDay(itemIds: List<Long>, targetDay: ShootDayModel) {
        val itemsToMove = project.scheduledItems.filter { itemIds.contains(it.id) }
        itemsToMove.forEach { it.shootDayId = targetDay.id }
        
        app.projects.update(project)
        
        // Clear selection and refresh UI
        val adapter = binding.recyclerView.adapter as? DailyScheduleAdapter
        adapter?.clearSelection()
        updateUI()
        invalidateOptionsMenu()
        
        val targetDayNum = project.schedule.indexOf(targetDay) + 1
        Snackbar.make(binding.root, "Moved ${itemsToMove.size} items to Day $targetDayNum", Snackbar.LENGTH_LONG).show()
    }
}
