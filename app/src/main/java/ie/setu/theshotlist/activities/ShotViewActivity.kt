package ie.setu.theshotlist.activities

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.chip.Chip
import com.squareup.picasso.Picasso
import ie.setu.theshotlist.R
import ie.setu.theshotlist.databinding.ActivityShotViewBinding
import ie.setu.theshotlist.main.MainApp
import ie.setu.theshotlist.models.ProjectModel
import ie.setu.theshotlist.models.SceneModel
import ie.setu.theshotlist.models.ShotModel
import java.util.*

class ShotViewActivity : AppCompatActivity() {

    private lateinit var binding: ActivityShotViewBinding
    private var shot = ShotModel()
    private var scene = SceneModel()
    private var project = ProjectModel()
    lateinit var app: MainApp

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityShotViewBinding.inflate(layoutInflater)
        setContentView(binding.root)

        app = application as MainApp

        if (intent.hasExtra("project")) {
            project = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra("project", ProjectModel::class.java)!!
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra("project")!!
            }
        }

        if (intent.hasExtra("scene")) {
            scene = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra("scene", SceneModel::class.java)!!
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra("scene")!!
            }
        }

        if (intent.hasExtra("shot")) {
            shot = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra("shot", ShotModel::class.java)!!
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra("shot")!!
            }
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        renderShot()

        binding.fabEdit.setOnClickListener {
            val launcherIntent = Intent(this, ShotActivity::class.java)
            launcherIntent.putExtra("shot_edit", shot)
            launcherIntent.putExtra("scene", scene)
            launcherIntent.putExtra("project", project)
            getEditResult.launch(launcherIntent)
        }
    }

    private fun renderShot() {
        binding.shotIdLabel.text = getString(R.string.label_shot_id, scene.number, shot.name.uppercase(Locale.getDefault()))
        binding.shotDescription.text = if (shot.description.isEmpty()) getString(R.string.label_noDescription) else shot.description
        binding.shotSize.text = shot.size
        binding.shotMovement.text = shot.movement

        binding.castChips.removeAllViews()
        shot.cast.forEach { castMember ->
            val chip = Chip(this).apply {
                text = castMember.scriptName
                isCheckable = false
                isCloseIconVisible = false
                isEnabled = false
            }
            binding.castChips.addView(chip)
        }

        if (shot.image != Uri.EMPTY) {
            Picasso.get()
                .load(shot.image)
                .placeholder(R.drawable.ic_shot_placeholder)
                .into(binding.shotImage)
        } else {
            binding.shotImage.setImageResource(R.drawable.ic_shot_placeholder)
        }
    }

    private val getEditResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            if (it.resultCode == RESULT_OK) {
                // Refresh data
                project = app.projects.findById(project.id)!!
                scene = project.scenes.find { it.id == scene.id }!!
                shot = scene.shots.find { it.id == shot.id }!!
                renderShot()
                setResult(RESULT_OK) // Signal ShotListActivity to refresh too
            }
        }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
