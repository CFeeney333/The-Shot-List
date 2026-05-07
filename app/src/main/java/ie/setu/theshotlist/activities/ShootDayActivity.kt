package ie.setu.theshotlist.activities

import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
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
        updateToolbarText()
        
        currentDayItems.clear()
        currentDayItems.addAll(project.scheduledItems.filter { it.shootDayId == shootDay.id })
        (binding.recyclerView.adapter as? DailyScheduleAdapter)?.refresh()
    }

    private fun initRecyclerView() {
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        currentDayItems = project.scheduledItems.filter { it.shootDayId == shootDay.id }.toMutableList()
        binding.recyclerView.adapter = DailyScheduleAdapter(project, currentDayItems, this)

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
        val scheduleItem = currentDayItems.find { it.id == item.id }
        val shot = project.scenes.flatMap { it.shots }.find { it.id == item.shotId }
        val scene = project.scenes.find { s -> s.shots.any { it.id == item.shotId } }
        
        if (shot != null && scheduleItem != null) {
            val castNames = if (shot.cast.isNotEmpty()) 
                "\n\nCast: " + shot.cast.joinToString { it.scriptName }
            else ""

            MaterialAlertDialogBuilder(this)
                .setTitle("Scene ${scene?.number ?: ""}${shot.name} Details")
                .setMessage("Size: ${shot.size}\nMovement: ${shot.movement}\nEst. Time: ${scheduleItem.durationMinutes} mins\n\nDescription: ${shot.description}$castNames")
                .setPositiveButton("Close", null)
                .setNeutralButton("Edit Time") { _, _ ->
                    showEditDurationDialog(scheduleItem)
                }
                .show()
        }
    }

    override fun onBreakClick(item: ScheduleItemModel) {
        showEditDurationDialog(item)
    }

    private fun showEditDurationDialog(item: ScheduleItemModel) {
        val dialogBinding = DialogAddBreakBinding.inflate(layoutInflater)
        
        if (item.type == ScheduleItemType.BREAK) {
            dialogBinding.titleInputLayout.visibility = View.VISIBLE
            dialogBinding.editTitle.setText(item.title)
        } else {
            // Hide title edit for shots, just show duration
            dialogBinding.titleInputLayout.visibility = View.GONE
        }
        
        dialogBinding.editDuration.setText(item.durationMinutes.toString())

        MaterialAlertDialogBuilder(this)
            .setTitle(if (item.type == ScheduleItemType.BREAK) "Edit Break" else "Edit Estimated Time")
            .setView(dialogBinding.root)
            .setPositiveButton("Save") { _, _ ->
                if (item.type == ScheduleItemType.BREAK) {
                    item.title = dialogBinding.editTitle.text.toString()
                }
                item.durationMinutes = dialogBinding.editDuration.text.toString().toIntOrNull() ?: 30
                syncChanges()
                updateUI()
            }
            .setNegativeButton("Cancel", null)
            .show()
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
        // Completion tracking will be added later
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
        val toggleExpand = menu.findItem(R.id.item_toggle_expand)
        val selectAll = menu.findItem(R.id.item_select_all)
        val delete = menu.findItem(R.id.item_delete)
        
        val adapter = binding.recyclerView.adapter as? DailyScheduleAdapter
        
        if (adapter != null) {
            if (adapter.isSelectionMode) {
                toggleExpand.isVisible = false
                selectAll.isVisible = true
                delete.isVisible = adapter.selectedItemIds.isNotEmpty()
                
                if (adapter.selectedItemIds.size == currentDayItems.size) {
                    selectAll.setIcon(R.drawable.ic_deselect_all)
                    selectAll.title = "Deselect All"
                } else {
                    selectAll.setIcon(R.drawable.ic_select_all)
                    selectAll.title = "Select All"
                }
                
                binding.toolbarTitle.text = getString(R.string.label_selected_count, adapter.selectedItemIds.size)
                binding.toolbarSubtitle.text = ""
                binding.fab.hide()
            } else {
                toggleExpand.isVisible = true
                selectAll.isVisible = false
                delete.isVisible = false
                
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
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        val adapter = binding.recyclerView.adapter as? DailyScheduleAdapter ?: return super.onOptionsItemSelected(item)
        return when (item.itemId) {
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
            else -> super.onOptionsItemSelected(item)
        }
    }
}
