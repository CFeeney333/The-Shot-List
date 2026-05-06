package ie.setu.theshotlist.activities

import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import ie.setu.theshotlist.R
import ie.setu.theshotlist.databinding.ActivityShootDayBinding
import ie.setu.theshotlist.main.MainApp
import ie.setu.theshotlist.models.ProjectModel
import ie.setu.theshotlist.models.ShootDayModel
import java.text.SimpleDateFormat
import java.util.*

class ShootDayActivity : AppCompatActivity() {

    private lateinit var binding: ActivityShootDayBinding
    private var project = ProjectModel()
    private var shootDay = ShootDayModel()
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
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        updateUI()
    }

    private fun updateUI() {
        val allDays = project.schedule
        val dayNumber = allDays.indexOfFirst { it.id == shootDay.id } + 1
        
        binding.toolbarTitle.text = getString(R.string.label_day_num, dayNumber)
        binding.toolbarSubtitle.text = sdf.format(shootDay.date).uppercase()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
