package ie.setu.theshotlist.activities

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import ie.setu.theshotlist.R
import ie.setu.theshotlist.databinding.ActivityShootDaySettingsBinding
import ie.setu.theshotlist.main.MainApp
import ie.setu.theshotlist.models.LocationModel
import ie.setu.theshotlist.models.ProjectModel
import ie.setu.theshotlist.models.ShootDayModel
import ie.setu.theshotlist.helpers.applyProjectTheme
import java.text.SimpleDateFormat
import java.util.*

class ShootDaySettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityShootDaySettingsBinding
    private var project = ProjectModel()
    private var shootDay = ShootDayModel()
    lateinit var app: MainApp
    private val calendar = Calendar.getInstance()
    private val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        app = application as MainApp

        if (intent.hasExtra("project_id")) {
            val projectId = intent.getLongExtra("project_id", 0L)
            project = app.projects.findById(projectId)!!
            applyProjectTheme(this, project)
        }

        super.onCreate(savedInstanceState)
        binding = ActivityShootDaySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (intent.hasExtra("shoot_day_edit")) {
            shootDay = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra("shoot_day_edit", ShootDayModel::class.java)!!
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra("shoot_day_edit")!!
            }
            updateUI()
        } else {
            // Default to today
            binding.shootDate.setText(sdf.format(shootDay.date))
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        binding.toolbarTitle.text = getString(R.string.title_activity_shoot_day)
        binding.toolbarSubtitle.text = project.title

        setupPickers()

        binding.btnSave.setOnClickListener {
            saveShootDay()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_shot, menu)
        return super.onCreateOptionsMenu(menu)
    }

    private fun updateUI() {
        binding.shootDate.setText(sdf.format(shootDay.date))
        binding.callTime.setText(shootDay.callTime)
    }

    private fun setupPickers() {
        binding.shootDate.setOnClickListener {
            DatePickerDialog(
                this,
                { _, year, month, day ->
                    calendar.set(year, month, day)
                    shootDay.date = calendar.time
                    binding.shootDate.setText(sdf.format(shootDay.date))
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        binding.callTime.setOnClickListener {
            val parts = shootDay.callTime.split(":")
            val hour = parts[0].toInt()
            val minute = parts[1].toInt()

            TimePickerDialog(
                this,
                { _, h, m ->
                    shootDay.callTime = String.format(Locale.getDefault(), "%02d:%02d", h, m)
                    binding.callTime.setText(shootDay.callTime)
                },
                hour,
                minute,
                true
            ).show()
        }
    }

    private fun saveShootDay() {
        if (intent.hasExtra("shoot_day_edit")) {
            val index = project.schedule.indexOfFirst { it.id == shootDay.id }
            if (index != -1) {
                project.schedule[index] = shootDay
            }
        } else {
            shootDay.id = System.currentTimeMillis()
            project.schedule.add(shootDay)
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
        onBackPressed()
        return true
    }
}
