package ie.setu.theshotlist.activities

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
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
import ie.setu.theshotlist.helpers.*
import java.text.SimpleDateFormat
import java.util.*

class ShootDayActivity : AppCompatActivity(), DailyScheduleListener {

    private lateinit var binding: ActivityShootDayBinding
    private var project = ProjectModel()
    private var shootDay = ShootDayModel()
    private var currentDayItems = mutableListOf<ScheduleItemModel>()
    lateinit var app: MainApp
    private var currentSearchText: String = ""
    private val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    private lateinit var itemTouchHelper: ItemTouchHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        app = application as MainApp

        if (intent.hasExtra("project_id")) {
            val projectId = intent.getLongExtra("project_id", 0L)
            project = app.projects.findById(projectId)!!
            applyProjectTheme(this, project)
        }

        super.onCreate(savedInstanceState)
        binding = ActivityShootDayBinding.inflate(layoutInflater)
        setContentView(binding.root)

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

    override fun onResume() {
        super.onResume()
        if (project.id != 0L) {
            project = app.projects.findById(project.id)!!
            updateUI()
        }
    }

    private fun updateUI() {
        // Refresh shootDay reference from project in case it was edited
        if (shootDay.id != -1L) {
            shootDay = project.schedule.find { it.id == shootDay.id } ?: shootDay
        }

        updateToolbarText()
        
        currentDayItems.clear()
        if (shootDay.id == -1L) {
            val scheduledShotIds = project.scheduledItems
                .filter { it.type == ScheduleItemType.SCENE }
                .mapNotNull { it.shotId }
                .toSet()

            project.scenes.forEach { scene ->
                scene.shots.forEach { shot ->
                    if (!scheduledShotIds.contains(shot.id)) {
                        currentDayItems.add(ScheduleItemModel(
                            id = shot.id, // Use shot id as item id
                            shootDayId = -1,
                            type = ScheduleItemType.SCENE,
                            sceneId = scene.id,
                            shotId = shot.id,
                            durationMinutes = 0
                        ))
                    }
                }
            }
            // Add any persistent backlog items (notes/breaks) if we decide to support them
            currentDayItems.addAll(project.scheduledItems.filter { it.shootDayId == -1L })
            
            // Sort by scene/shot order (Slate Order)
            currentDayItems.sortWith(Comparator { item1, item2 ->
                if (item1.type == ScheduleItemType.SCENE && item2.type == ScheduleItemType.SCENE) {
                    val scene1 = project.scenes.find { it.id == item1.sceneId }
                    val scene2 = project.scenes.find { it.id == item2.sceneId }
                    
                    if (scene1 != null && scene2 != null && scene1.id != scene2.id) {
                        return@Comparator scene1.number.compareTo(scene2.number)
                    }
                    
                    val shot1 = scene1?.shots?.find { it.id == item1.shotId }
                    val shot2 = scene2?.shots?.find { it.id == item2.shotId }
                    
                    if (shot1 != null && shot2 != null) {
                        return@Comparator shotSlateComparator.compare(shot1, shot2)
                    }
                }
                item1.id.compareTo(item2.id)
            })
        } else {
            currentDayItems.addAll(project.scheduledItems.filter { it.shootDayId == shootDay.id })
        }
        (binding.recyclerView.adapter as? DailyScheduleAdapter)?.refresh(project)
    }

    private fun initRecyclerView() {
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        
        loadRecyclerView()

        itemTouchHelper = ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(
            if (shootDay.id == -1L) 0 else ItemTouchHelper.UP or ItemTouchHelper.DOWN, 0
        ) {
            override fun isLongPressDragEnabled(): Boolean = false

            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                if (shootDay.id == -1L || currentSearchText.isNotEmpty()) return false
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

    private fun loadRecyclerView() {
        val allItems = if (shootDay.id == -1L) {
            // Get initial backlog items
            val scheduledShotIds = project.scheduledItems
                .filter { it.type == ScheduleItemType.SCENE }
                .mapNotNull { it.shotId }
                .toSet()

            val backlogItems = mutableListOf<ScheduleItemModel>()
            project.scenes.forEach { scene ->
                scene.shots.forEach { shot ->
                    if (!scheduledShotIds.contains(shot.id)) {
                        backlogItems.add(ScheduleItemModel(
                            id = shot.id,
                            shootDayId = -1,
                            type = ScheduleItemType.SCENE,
                            sceneId = scene.id,
                            shotId = shot.id,
                            durationMinutes = 0
                        ))
                    }
                }
            }
            backlogItems.addAll(project.scheduledItems.filter { it.shootDayId == -1L })
            backlogItems.sortWith(Comparator { item1, item2 ->
                if (item1.type == ScheduleItemType.SCENE && item2.type == ScheduleItemType.SCENE) {
                    val scene1 = project.scenes.find { it.id == item1.sceneId }
                    val scene2 = project.scenes.find { it.id == item2.sceneId }
                    
                    if (scene1 != null && scene2 != null && scene1.id != scene2.id) {
                        return@Comparator scene1.number.compareTo(scene2.number)
                    }

                    val shot1 = scene1?.shots?.find { it.id == item1.shotId }
                    val shot2 = scene2?.shots?.find { it.id == item2.shotId }
                    
                    if (shot1 != null && shot2 != null) {
                        return@Comparator shotSlateComparator.compare(shot1, shot2)
                    }
                }
                item1.id.compareTo(item2.id)
            })
            backlogItems
        } else {
            project.scheduledItems.filter { it.shootDayId == shootDay.id }
        }

        val filteredItems = if (currentSearchText.isEmpty()) {
            allItems
        } else {
            allItems.filter { item ->
                when (item.type) {
                    ScheduleItemType.SCENE -> {
                        val scene = project.scenes.find { it.id == item.sceneId }
                        val shot = scene?.shots?.find { it.id == item.shotId }
                        val sceneMatch = scene?.number?.toString()?.contains(currentSearchText) == true ||
                                        scene?.description?.lowercase()?.contains(currentSearchText.lowercase()) == true ||
                                        scene?.location?.name?.lowercase()?.contains(currentSearchText.lowercase()) == true
                        val shotMatch = shot?.name?.lowercase()?.contains(currentSearchText.lowercase()) == true ||
                                       shot?.description?.lowercase()?.contains(currentSearchText.lowercase()) == true ||
                                       shot?.movement?.lowercase()?.contains(currentSearchText.lowercase()) == true ||
                                       shot?.size?.lowercase()?.contains(currentSearchText.lowercase()) == true
                        
                        sceneMatch || shotMatch
                    }
                    ScheduleItemType.BREAK, ScheduleItemType.NOTE -> {
                        item.title.lowercase().contains(currentSearchText.lowercase())
                    }
                    else -> false
                }
            }
        }

        if (binding.recyclerView.adapter == null) {
            currentDayItems.clear()
            currentDayItems.addAll(filteredItems)
            binding.recyclerView.adapter = DailyScheduleAdapter(project, currentDayItems, shootDay.callTime, this, shootDay.id == -1L).apply {
                if (currentSearchText.isNotEmpty()) {
                    this.expandAll()
                } else {
                    this.collapseAll()
                }
            }
        } else {
            val adapter = binding.recyclerView.adapter as DailyScheduleAdapter
            adapter.setItems(filteredItems)
            if (currentSearchText.isNotEmpty()) {
                adapter.expandAll()
            } else {
                adapter.collapseAll()
            }
        }
    }

    private fun syncChanges() {
        if (shootDay.id == -1L) {
            // For backlog, we only sync non-scene items (Notes/Breaks)
            project.scheduledItems.removeAll { it.shootDayId == -1L }
            project.scheduledItems.addAll(currentDayItems.filter { it.type != ScheduleItemType.SCENE })
        } else {
            project.scheduledItems.removeAll { it.shootDayId == shootDay.id }
            project.scheduledItems.addAll(currentDayItems)
        }
        app.projects.update(project)
    }

    private fun getItemsForDay() = currentDayItems

    private fun showAddMenu() {
        val options = if (shootDay.id == -1L) arrayOf("Add Break", "Add Note") else arrayOf("Add Scenes/Shots", "Add Break", "Add Note")
        MaterialAlertDialogBuilder(this)
            .setTitle("Add to Schedule")
            .setItems(options) { _, which ->
                if (shootDay.id == -1L) {
                    when (which) {
                        0 -> showBreakDialog()
                        1 -> showNoteDialog()
                    }
                } else {
                    when (which) {
                        0 -> showScenePicker()
                        1 -> showBreakDialog()
                        2 -> showNoteDialog()
                    }
                }
            }
            .show()
    }

    private fun showNoteDialog() {
        val dialogBinding = DialogAddBreakBinding.inflate(layoutInflater)
        dialogBinding.titleInputLayout.hint = "Note Content"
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
        val launcherIntent = Intent(this, ScheduleItemViewActivity::class.java)
        launcherIntent.putExtra("project_id", project.id)
        launcherIntent.putExtra("schedule_item", item)
        getDetailsResult.launch(launcherIntent)
    }

    override fun onBreakClick(item: ScheduleItemModel) {
        val launcherIntent = Intent(this, ScheduleItemViewActivity::class.java)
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

        val searchItem = menu.findItem(R.id.item_search)
        val searchView = searchItem.actionView as SearchView

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false
            override fun onQueryTextChange(newText: String?): Boolean {
                currentSearchText = newText ?: ""
                loadRecyclerView()
                return true
            }
        })

        searchItem.setOnActionExpandListener(object : MenuItem.OnActionExpandListener {
            override fun onMenuItemActionExpand(item: MenuItem): Boolean {
                binding.toolbarTitle.visibility = View.GONE
                binding.toolbarSubtitle.visibility = View.GONE
                return true
            }

            override fun onMenuItemActionCollapse(item: MenuItem): Boolean {
                binding.toolbarTitle.visibility = View.VISIBLE
                binding.toolbarSubtitle.visibility = View.VISIBLE
                currentSearchText = ""
                loadRecyclerView()
                return true
            }
        })

        return true
    }

    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        val searchItem = menu.findItem(R.id.item_search)
        val toggleExpand = menu.findItem(R.id.item_toggle_expand)
        val selectAll = menu.findItem(R.id.item_select_all)
        val edit = menu.findItem(R.id.item_edit_selected)
        val delete = menu.findItem(R.id.item_delete)
        val move = menu.findItem(R.id.item_move)
        
        val adapter = binding.recyclerView.adapter as? DailyScheduleAdapter
        
        if (adapter != null) {
            if (adapter.isSelectionMode) {
                searchItem.isVisible = false
                toggleExpand.isVisible = false
                selectAll.isVisible = true
                edit.isVisible = adapter.selectedItemIds.size == 1
                delete.isVisible = adapter.selectedItemIds.isNotEmpty() && shootDay.id != -1L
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
                searchItem.isVisible = true
                toggleExpand.isVisible = true
                selectAll.isVisible = false
                edit.isVisible = false
                delete.isVisible = false
                move.isVisible = false
                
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
        if (shootDay.id == -1L) {
            binding.toolbarTitle.text = getString(R.string.label_backlog)
            binding.toolbarSubtitle.text = "UNSCHEDULED SHOTS"
            binding.dayCallTime.visibility = View.GONE
            binding.dayWrapTime.visibility = View.GONE
            binding.divider1.visibility = View.GONE
            binding.divider2.visibility = View.GONE
            
            val shotCount = currentDayItems.count { it.type == ScheduleItemType.SCENE }
            val sceneCount = currentDayItems.filter { it.type == ScheduleItemType.SCENE }.map { it.sceneId }.distinct().size
            binding.dayStats.text = getString(R.string.label_schedule_stats, sceneCount, shotCount)
            return
        }

        binding.dayCallTime.visibility = View.VISIBLE
        binding.dayWrapTime.visibility = View.VISIBLE
        binding.divider1.visibility = View.VISIBLE
        binding.divider2.visibility = View.VISIBLE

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
            R.id.item_edit_selected -> {
                val selectedId = adapter.selectedItemIds.firstOrNull()
                if (selectedId != null) {
                    val itemToEdit = currentDayItems.find { it.id == selectedId }
                    if (itemToEdit != null) {
                        val launcherIntent = Intent(this, ScheduleItemActivity::class.java)
                        launcherIntent.putExtra("project_id", project.id)
                        launcherIntent.putExtra("schedule_item", itemToEdit)
                        getDetailsResult.launch(launcherIntent)
                        adapter.clearSelection()
                        invalidateOptionsMenu()
                    }
                }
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
        
        // Add Backlog option if not already in backlog
        val showBacklogOption = shootDay.id != -1L
        
        val dayStrings = otherDays.map { day ->
            val dayNumber = project.schedule.indexOf(day) + 1
            "Day $dayNumber - ${sdf.format(day.date)}"
        }.toMutableList()
        
        if (showBacklogOption) {
            dayStrings.add(0, "BACKLOG")
        }

        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.title_select_day)
            .setItems(dayStrings.toTypedArray()) { _, which ->
                if (showBacklogOption && which == 0) {
                    moveItemsToBacklog(selectedIds)
                } else {
                    val targetIndex = if (showBacklogOption) which - 1 else which
                    val targetDay = otherDays[targetIndex]
                    moveItemsToDay(selectedIds, targetDay)
                }
            }
            .setNegativeButton(R.string.dialog_negative_cancel, null)
            .show()
    }

    private fun moveItemsToBacklog(itemIds: List<Long>) {
        // Keep the items but move them to the backlog (shootDayId = -1)
        // This preserves their duration and notes.
        project.scheduledItems.filter { itemIds.contains(it.id) }.forEach { it.shootDayId = -1L }
        
        app.projects.update(project)
        
        val adapter = binding.recyclerView.adapter as? DailyScheduleAdapter
        adapter?.clearSelection()
        updateUI()
        invalidateOptionsMenu()
        
        Snackbar.make(binding.root, "Moved ${itemIds.size} items to Backlog", Snackbar.LENGTH_LONG).show()
    }

    private fun moveItemsToDay(itemIds: List<Long>, targetDay: ShootDayModel) {
        val itemsToMove = mutableListOf<ScheduleItemModel>()
        
        if (shootDay.id == -1L) {
            // Moving from Backlog to a Day
            currentDayItems.filter { itemIds.contains(it.id) }.forEach { item ->
                val persistentItem = project.scheduledItems.find { it.id == item.id }
                if (persistentItem != null) {
                    // It was already persistent in the backlog
                    persistentItem.shootDayId = targetDay.id
                    itemsToMove.add(persistentItem)
                } else {
                    // It was a virtual item, create a real one now
                    val newItem = ScheduleItemModel(
                        id = System.currentTimeMillis() + (item.shotId ?: 0L),
                        shootDayId = targetDay.id,
                        type = item.type,
                        sceneId = item.sceneId,
                        shotId = item.shotId,
                        durationMinutes = item.durationMinutes,
                        notes = item.notes,
                        title = item.title
                    )
                    project.scheduledItems.add(newItem)
                    itemsToMove.add(newItem)
                }
            }
        } else {
            // Moving from one Day to another Day
            project.scheduledItems.filter { itemIds.contains(it.id) }.forEach { item ->
                item.shootDayId = targetDay.id
                itemsToMove.add(item)
            }
        }
        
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
