package ie.setu.theshotlist.activities

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import ie.setu.theshotlist.R
import ie.setu.theshotlist.adapters.BacklogData
import ie.setu.theshotlist.adapters.ScheduleAdapter
import ie.setu.theshotlist.adapters.ScheduleListener
import ie.setu.theshotlist.databinding.ActivityScheduleListBinding
import ie.setu.theshotlist.main.MainApp
import ie.setu.theshotlist.models.ProjectModel
import ie.setu.theshotlist.models.ScheduleItemType
import ie.setu.theshotlist.models.ShootDayModel
import ie.setu.theshotlist.helpers.*
import java.text.SimpleDateFormat
import java.util.*

class ScheduleListActivity : AppCompatActivity(), ScheduleListener {

    private lateinit var binding: ActivityScheduleListBinding
    private var project = ProjectModel()
    lateinit var app: MainApp
    private var isSelectionMode = false
    private var currentSearchText: String = ""
    private val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        app = application as MainApp
        loadProject()
        applyProjectTheme(this, project)

        super.onCreate(savedInstanceState)
        binding = ActivityScheduleListBinding.inflate(layoutInflater)
        setContentView(binding.root)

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
        updateToolbar()
    }

    private fun updateToolbar() {
        val adapter = binding.recyclerView.adapter as? ScheduleAdapter
        val count = adapter?.selectedDayIds?.size ?: 0

        if (isSelectionMode) {
            binding.toolbarTitle.text = getString(R.string.label_selected_count, count)
            binding.toolbarSubtitle.visibility = View.GONE
            binding.statBar.visibility = View.GONE
            binding.toolbar.setNavigationIcon(R.drawable.ic_close)
            binding.toolbar.setNavigationOnClickListener { 
                exitSelectionMode()
            }
        } else {
            binding.toolbarTitle.text = getString(R.string.title_activity_schedule)
            binding.toolbarSubtitle.text = project.title
            binding.toolbarSubtitle.visibility = View.VISIBLE
            binding.statBar.text = getString(R.string.label_day_count, project.schedule.size)
            binding.statBar.visibility = View.VISIBLE
            binding.toolbar.setNavigationIcon(R.drawable.ic_back)
            binding.toolbar.setNavigationOnClickListener { 
                onBackPressedDispatcher.onBackPressed()
            }
        }
        invalidateOptionsMenu()
    }

    private fun setupRecyclerView() {
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        loadSchedule()
    }

    private fun loadSchedule() {
        val allDaysWithNumbers = project.schedule.mapIndexed { index, day -> day to (index + 1) }

        val filteredDays = if (currentSearchText.isEmpty()) {
            allDaysWithNumbers
        } else {
            allDaysWithNumbers.filter { (day, number) ->
                val dayLabel = "Day $number"
                dayLabel.lowercase().contains(currentSearchText.lowercase()) ||
                sdf.format(day.date).lowercase().contains(currentSearchText.lowercase()) ||
                day.callTime.contains(currentSearchText)
            }
        }

        val backlogItems = project.scheduledItems.filter { it.shootDayId == -1L }
        val dayShotIds = project.scheduledItems
            .filter { it.shootDayId != -1L && it.type == ScheduleItemType.SCENE }
            .mapNotNull { it.shotId }
            .toSet()

        val backlogShots = project.scenes
            .sortedBy { it.number }
            .flatMap { scene ->
                scene.shots
                    .filter { !dayShotIds.contains(it.id) }
                    .sortedWith(shotSlateComparator)
            }
        
        var totalBacklogDuration = 0
        backlogShots.forEach { shot ->
            val pItem = backlogItems.find { it.shotId == shot.id }
            totalBacklogDuration += pItem?.durationMinutes ?: 15
        }
        // Add duration of breaks in backlog
        totalBacklogDuration += backlogItems.filter { it.type == ScheduleItemType.BREAK }.sumOf { it.durationMinutes }
        
        val backlogData = if (backlogShots.isNotEmpty()) {
            BacklogData(backlogShots.size, totalBacklogDuration)
        } else null
        
        val adapter = binding.recyclerView.adapter as? ScheduleAdapter
        if (adapter == null) {
            binding.recyclerView.adapter = ScheduleAdapter(filteredDays, backlogData, project.schedule.size, this).apply {
                this.isSelectionMode = this@ScheduleListActivity.isSelectionMode
            }
        } else {
            binding.recyclerView.adapter = ScheduleAdapter(filteredDays, backlogData, project.schedule.size, this).apply {
                this.isSelectionMode = this@ScheduleListActivity.isSelectionMode
                adapter.selectedDayIds.forEach { this.selectedDayIds.add(it) }
            }
        }
    }

    private fun exitSelectionMode() {
        isSelectionMode = false
        val adapter = binding.recyclerView.adapter as? ScheduleAdapter
        adapter?.clearSelection()
        adapter?.isSelectionMode = false
        updateToolbar()
        loadSchedule()
    }

    override fun onShootDayClick(shootDay: ShootDayModel) {
        if (isSelectionMode) {
            toggleSelection(shootDay)
        } else {
            val launcherIntent = Intent(this, ShootDayActivity::class.java)
            launcherIntent.putExtra("project_id", project.id)
            launcherIntent.putExtra("shoot_day", shootDay)
            getClickResult.launch(launcherIntent)
        }
    }

    override fun onShootDayLongClick(shootDay: ShootDayModel) {
        if (!isSelectionMode) {
            isSelectionMode = true
        }
        toggleSelection(shootDay)
    }

    override fun onBacklogClick() {
        val backlogDay = ShootDayModel(id = -1, callTime = "00:00")
        val launcherIntent = Intent(this, ShootDayActivity::class.java)
        launcherIntent.putExtra("project_id", project.id)
        launcherIntent.putExtra("shoot_day", backlogDay)
        getClickResult.launch(launcherIntent)
    }

    private fun toggleSelection(shootDay: ShootDayModel) {
        val adapter = binding.recyclerView.adapter as? ScheduleAdapter
        adapter?.let {
            it.isSelectionMode = true
            it.toggleSelection(shootDay.id)
            updateToolbar()
        }
    }

    private fun showDeleteSelectedConfirmationDialog() {
        val adapter = binding.recyclerView.adapter as? ScheduleAdapter ?: return
        val selectedIds = adapter.selectedDayIds.toList()
        
        AlertDialog.Builder(this)
            .setTitle(R.string.dialog_delete_shoot_days_title)
            .setMessage(getString(R.string.dialog_delete_shoot_days_message, selectedIds.size))
            .setPositiveButton(R.string.dialog_positive_delete) { _, _ ->
                selectedIds.forEach { id ->
                    val dayToDelete = project.schedule.find { it.id == id }
                    if (dayToDelete != null) {
                        project.schedule.remove(dayToDelete)
                    }
                }
                app.projects.update(project)
                exitSelectionMode()
            }
            .setNegativeButton(R.string.dialog_negative_cancel, null)
            .show()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        if (isSelectionMode) {
            menuInflater.inflate(R.menu.menu_project_selection, menu)
            val adapter = binding.recyclerView.adapter as? ScheduleAdapter
            val count = adapter?.selectedDayIds?.size ?: 0
            
            menu.findItem(R.id.item_select_all)?.let { item ->
                if (count == adapter?.itemCount && count > 0) {
                    item.setIcon(R.drawable.ic_deselect_all)
                } else {
                    item.setIcon(R.drawable.ic_select_all)
                }
            }
            menu.findItem(R.id.item_edit_selected)?.isVisible = count == 1
            menu.findItem(R.id.item_delete_selected)?.isEnabled = count > 0
        } else {
            menuInflater.inflate(R.menu.menu_schedule_list, menu)

            val searchItem = menu.findItem(R.id.item_search_schedule)
            val searchView = searchItem.actionView as SearchView

            searchItem.setOnActionExpandListener(object : MenuItem.OnActionExpandListener {
                override fun onMenuItemActionExpand(item: MenuItem): Boolean {
                    binding.toolbarTitle.visibility = View.GONE
                    binding.toolbarSubtitle.visibility = View.GONE
                    return true
                }

                override fun onMenuItemActionCollapse(item: MenuItem): Boolean {
                    binding.toolbarTitle.visibility = View.VISIBLE
                    binding.toolbarSubtitle.visibility = View.VISIBLE
                    return true
                }
            })

            searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
                override fun onQueryTextSubmit(query: String?): Boolean {
                    return false
                }

                override fun onQueryTextChange(newText: String?): Boolean {
                    currentSearchText = newText ?: ""
                    loadSchedule()
                    return true
                }
            })
        }
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.item_select_all -> {
                val adapter = binding.recyclerView.adapter as? ScheduleAdapter
                adapter?.selectAll()
                updateToolbar()
                true
            }
            R.id.item_delete_selected -> {
                showDeleteSelectedConfirmationDialog()
                true
            }
            R.id.item_edit_selected -> {
                val adapter = binding.recyclerView.adapter as ScheduleAdapter
                val selectedId = adapter.selectedDayIds.firstOrNull()
                if (selectedId != null) {
                    val dayToEdit = project.schedule.find { it.id == selectedId }
                    if (dayToEdit != null) {
                        val launcherIntent = Intent(this, ShootDaySettingsActivity::class.java)
                        launcherIntent.putExtra("project_id", project.id)
                        launcherIntent.putExtra("shoot_day_edit", dayToEdit)
                        getClickResult.launch(launcherIntent)
                        exitSelectionMode()
                    }
                }
                true
            }
            android.R.id.home -> {
                if (isSelectionMode) {
                    exitSelectionMode()
                } else {
                    onBackPressedDispatcher.onBackPressed()
                }
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private val getClickResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            // onResume handles refresh
        }

    override fun onResume() {
        super.onResume()
        project = app.projects.findById(project.id)!!
        if (ie.setu.theshotlist.helpers.isThemeChanged(this, project)) {
            recreate()
        } else {
            updateToolbar()
            loadSchedule()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
