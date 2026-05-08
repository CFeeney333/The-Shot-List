package ie.setu.theshotlist.activities

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.squareup.picasso.Picasso
import ie.setu.theshotlist.R
import ie.setu.theshotlist.databinding.ActivityScheduleItemViewBinding
import ie.setu.theshotlist.main.MainApp
import ie.setu.theshotlist.models.ProjectModel
import ie.setu.theshotlist.models.ScheduleItemModel
import ie.setu.theshotlist.models.ScheduleItemType
import ie.setu.theshotlist.helpers.applyProjectTheme
import java.util.*

class ScheduleItemViewActivity : AppCompatActivity() {

    private lateinit var binding: ActivityScheduleItemViewBinding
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
        binding = ActivityScheduleItemViewBinding.inflate(layoutInflater)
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

        renderItem()

        binding.fabEdit.setOnClickListener {
            val launcherIntent = Intent(this, ScheduleItemActivity::class.java)
            launcherIntent.putExtra("project_id", project.id)
            launcherIntent.putExtra("schedule_item", item)
            getEditResult.launch(launcherIntent)
        }
    }

    private fun renderItem() {
        if (item.type == ScheduleItemType.SCENE) {
            val scene = project.scenes.find { s -> s.shots.any { it.id == item.shotId } }
            val shot = scene?.shots?.find { it.id == item.shotId }
            
            if (shot != null) {
                binding.toolbarTitle.text = getString(R.string.label_shot_id, scene.number, shot.name.uppercase(Locale.getDefault()))
                binding.toolbarSubtitle.text = getString(R.string.label_shot_details)
                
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
            binding.labelShotSpecs.visibility = View.VISIBLE
            binding.cardShotSpecs.visibility = View.VISIBLE
        } else {
            binding.toolbarTitle.text = item.title.uppercase(Locale.getDefault())
            binding.toolbarSubtitle.text = if (item.type == ScheduleItemType.BREAK) getString(R.string.label_break_details) else getString(R.string.label_production_note)
            
            binding.labelShotSpecs.visibility = View.GONE
            binding.cardShotSpecs.visibility = View.GONE
            binding.imageCard.visibility = View.GONE
        }

        binding.viewDuration.text = getString(R.string.label_duration_format, item.durationMinutes)
        binding.viewNotes.text = if (item.notes.isEmpty()) getString(R.string.label_no_notes_provided) else item.notes
    }

    private val getEditResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            if (it.resultCode == RESULT_OK) {
                project = app.projects.findById(project.id)!!
                item = project.scheduledItems.find { it.id == item.id } ?: item
                renderItem()
                setResult(RESULT_OK)
            }
        }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
