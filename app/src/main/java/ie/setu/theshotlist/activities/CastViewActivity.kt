package ie.setu.theshotlist.activities

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.squareup.picasso.Picasso
import ie.setu.theshotlist.R
import ie.setu.theshotlist.databinding.ActivityCastViewBinding
import ie.setu.theshotlist.main.MainApp
import ie.setu.theshotlist.models.CastModel
import ie.setu.theshotlist.models.ProjectModel
import ie.setu.theshotlist.helpers.applyProjectTheme

class CastViewActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCastViewBinding
    private var cast = CastModel()
    private var project = ProjectModel()
    lateinit var app: MainApp

    override fun onCreate(savedInstanceState: Bundle?) {
        app = application as MainApp

        if (intent.hasExtra("project")) {
            project = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra("project", ProjectModel::class.java)!!
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra("project")!!
            }
            applyProjectTheme(this, project)
        }

        super.onCreate(savedInstanceState)
        binding = ActivityCastViewBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (intent.hasExtra("cast")) {
            cast = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra("cast", CastModel::class.java)!!
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra("cast")!!
            }
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        renderCast()

        binding.fabEdit.setOnClickListener {
            val launcherIntent = Intent(this, CastActivity::class.java)
            launcherIntent.putExtra("cast_edit", cast)
            launcherIntent.putExtra("project", project)
            getEditResult.launch(launcherIntent)
        }
    }

    private fun renderCast() {
        binding.scriptName.text = cast.scriptName
        binding.realName.text = cast.realName
        binding.castAge.text = cast.age.toString()
        binding.castGender.text = cast.gender
        binding.castHeight.text = getString(R.string.label_height_format, cast.heightCm)
        binding.castPhone.text = if (cast.phone.isEmpty()) getString(R.string.label_not_provided) else cast.phone
        binding.castEmail.text = if (cast.email.isEmpty()) getString(R.string.label_not_provided) else cast.email

        if (cast.image != Uri.EMPTY) {
            Picasso.get()
                .load(cast.image)
                .placeholder(R.drawable.ic_shot_placeholder)
                .into(binding.castImage)
        } else {
            binding.castImage.setImageResource(R.drawable.ic_shot_placeholder)
        }
    }

    private val getEditResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            if (it.resultCode == RESULT_OK) {
                project = app.projects.findById(project.id)!!
                cast = project.cast.find { it.id == cast.id }!!
                renderCast()
                setResult(RESULT_OK)
            }
        }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
