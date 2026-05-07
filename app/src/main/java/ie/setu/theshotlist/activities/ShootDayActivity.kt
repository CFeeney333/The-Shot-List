package ie.setu.theshotlist.activities

import android.os.Build
import android.os.Bundle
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
        currentDayItems = project.scheduledItems.filter { it.shootDayId == shootDay.id }.toMutableList()
        binding.recyclerView.adapter = DailyScheduleAdapter(project, currentDayItems, this)

        val itemTouchHelper = ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(
            ItemTouchHelper.UP or ItemTouchHelper.DOWN, 0
        ) {
            private var lastHoverPosition = -1
            private var hoverRunnable: Runnable? = null
            private val handler = android.os.Handler(android.os.Looper.getMainLooper())

            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                val fromPos = viewHolder.bindingAdapterPosition
                val toPos = target.bindingAdapterPosition
                
                // Hover logic for expansion
                if (toPos != lastHoverPosition) {
                    lastHoverPosition = toPos
                    hoverRunnable?.let { handler.removeCallbacks(it) }
                    hoverRunnable = Runnable {
                        (recyclerView.adapter as? DailyScheduleAdapter)?.onHoverHeader(toPos)
                    }
                    handler.postDelayed(hoverRunnable!!, 800)
                }
                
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
                hoverRunnable?.let { handler.removeCallbacks(it) }
                lastHoverPosition = -1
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
