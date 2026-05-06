package ie.setu.theshotlist.activities

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import ie.setu.theshotlist.adapters.ScheduleAdapter
import ie.setu.theshotlist.adapters.ScheduleListener
import ie.setu.theshotlist.databinding.ActivityScheduleListBinding
import ie.setu.theshotlist.main.MainApp
import ie.setu.theshotlist.models.ProjectModel
import ie.setu.theshotlist.models.ShootDayModel
import ie.setu.theshotlist.R
import java.text.SimpleDateFormat
import java.util.*

class ScheduleListActivity : AppCompatActivity(), ScheduleListener {

    private lateinit var binding: ActivityScheduleListBinding
    private var project = ProjectModel()
    lateinit var app: MainApp
    private var currentSearchText: String = ""
    private val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityScheduleListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        app = application as MainApp

        loadProject()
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

        binding.toolbarTitle.text = getString(R.string.title_activity_schedule)
        binding.toolbarSubtitle.text = project.title
        binding.statBar.text = getString(R.string.label_day_count, project.schedule.size)
    }

    private fun setupRecyclerView() {
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        loadSchedule()
    }

    private fun loadSchedule() {
        // Map days to their original absolute numbers (1, 2, 3...)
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
        binding.recyclerView.adapter = ScheduleAdapter(filteredDays, this)
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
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

        return true
    }

    private val getClickResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            project = app.projects.findById(project.id)!!
            setupToolbar()
            loadSchedule()
        }

    override fun onShootDayClick(shootDay: ShootDayModel) {
        val launcherIntent = Intent(this, ShootDaySettingsActivity::class.java)
        launcherIntent.putExtra("project_id", project.id)
        launcherIntent.putExtra("shoot_day_edit", shootDay)
        getClickResult.launch(launcherIntent)
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
