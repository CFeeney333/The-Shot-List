package ie.setu.theshotlist.activities

import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.squareup.picasso.Picasso
import ie.setu.theshotlist.R
import ie.setu.theshotlist.databinding.ActivityScheduleItemBinding
import ie.setu.theshotlist.main.MainApp
import ie.setu.theshotlist.models.ProjectModel
import ie.setu.theshotlist.models.ScheduleItemModel
import ie.setu.theshotlist.models.ScheduleItemType
import ie.setu.theshotlist.models.ShotModel
import ie.setu.theshotlist.helpers.applyProjectTheme

class ScheduleItemActivity : AppCompatActivity() {

    private lateinit var binding: ActivityScheduleItemBinding
    private var project = ProjectModel()
    private var item = ScheduleItemModel()
    lateinit var app: MainApp

    override fun onCreate(savedInstanceState: Bundle?) {
        app = application as MainApp

        if (intent.hasExtra("project_id")) {
            val projectId = intent.getLongExtra("project_id", 0L)
            project = app.projects.findById(projectId)!!
            applyProjectTheme(this, project)
        }

        super.onCreate(savedInstanceState)
        binding = ActivityScheduleItemBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (intent.hasExtra("schedule_item")) {
            item = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra("schedule_item", ScheduleItemModel::class.java)!!
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra("schedule_item")!!
            }
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        displayItemDetails()

        binding.btnSave.setOnClickListener {
            saveChanges()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_shot, menu)
        return super.onCreateOptionsMenu(menu)
    }

    private fun displayItemDetails() {
        if (item.type == ScheduleItemType.SCENE) {
            val scene = project.scenes.find { s -> s.shots.any { it.id == item.shotId } }
            val shot = scene?.shots?.find { it.id == item.shotId }
            
            if (shot != null) {
                binding.toolbarTitle.text = getString(R.string.label_shot_id, scene.number, shot.name)
                
                val castList = if (shot.cast.isNotEmpty()) 
                    "\nCAST: " + shot.cast.joinToString { it.scriptName }
                else ""
                
                binding.shotSpecs.text = getString(R.string.label_shot_specs_format, shot.size, shot.movement, castList)
                binding.shotDescription.text = shot.description

                if (shot.image != Uri.EMPTY) {
                    binding.imageCard.visibility = View.VISIBLE
                    Picasso.get().load(shot.image).into(binding.shotImage)
                }
            }
            binding.titleLayout.visibility = View.GONE
        } else if (item.type == ScheduleItemType.BREAK) {
            binding.toolbarTitle.text = item.title
            binding.toolbarSubtitle.text = "BREAK DETAILS"
            binding.shotSpecs.text = "TYPE: ${item.title.uppercase()}"
            binding.shotDescription.text = "Scheduled break in production."
            
            binding.titleLayout.visibility = View.VISIBLE
            binding.editTitle.setText(item.title)
        } else if (item.type == ScheduleItemType.NOTE) {
            binding.toolbarTitle.text = "PRODUCTION NOTE"
            binding.toolbarSubtitle.text = "GENERAL NOTE"
            binding.shotSpecs.text = "TYPE: PRODUCTION NOTE"
            binding.shotDescription.text = "General information for the crew."
            
            binding.titleLayout.visibility = View.VISIBLE
            binding.editTitle.setText(item.title)
            binding.durationLayout.visibility = View.GONE
        }

        binding.editDuration.setText(item.durationMinutes.toString())
        binding.editNotes.setText(item.notes)
    }

    private fun saveChanges() {
        if (item.type == ScheduleItemType.BREAK || item.type == ScheduleItemType.NOTE) {
            item.title = binding.editTitle.text.toString()
        }
        item.durationMinutes = binding.editDuration.text.toString().toIntOrNull() ?: 0
        item.notes = binding.editNotes.text.toString()

        // Update in project
        val index = project.scheduledItems.indexOfFirst { it.id == item.id }
        if (index != -1) {
            project.scheduledItems[index] = item
        } else {
            // Item not in scheduledItems yet (e.g., virtual backlog item)
            project.scheduledItems.add(item)
        }
        app.projects.update(project)

        setResult(RESULT_OK)
        finish()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.item_cancel -> {
                finish()
            }
            android.R.id.home -> {
                finish()
            }
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
