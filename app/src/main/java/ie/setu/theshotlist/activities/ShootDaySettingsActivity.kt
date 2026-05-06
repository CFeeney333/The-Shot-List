package ie.setu.theshotlist.activities

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Build
import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import ie.setu.theshotlist.R
import ie.setu.theshotlist.databinding.ActivityShootDaySettingsBinding
import ie.setu.theshotlist.main.MainApp
import ie.setu.theshotlist.models.LocationModel
import ie.setu.theshotlist.models.ProjectModel
import ie.setu.theshotlist.models.ShootDayModel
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
        super.onCreate(savedInstanceState)
        binding = ActivityShootDaySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        app = application as MainApp

        if (intent.hasExtra("project_id")) {
            val projectId = intent.getLongExtra("project_id", 0L)
            project = app.projects.findById(projectId)!!
        }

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
        setupLocationDropdown()

        binding.btnSave.setOnClickListener {
            saveShootDay()
        }
    }

    private fun updateUI() {
        binding.shootDate.setText(sdf.format(shootDay.date))
        binding.callTime.setText(shootDay.callTime)
        shootDay.location?.let {
            binding.shootLocation.setText(it.name.uppercase(), false)
        }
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

    private fun setupLocationDropdown() {
        val locations = project.locations.map { it.name.uppercase() }.sorted()
        val adapter = ArrayAdapter(this, R.layout.shot_dropdown_item, locations)
        binding.shootLocation.setAdapter(adapter)
    }

    private fun saveShootDay() {
        val locationName = binding.shootLocation.text.toString()
        if (locationName.isEmpty()) {
            Snackbar.make(binding.root, R.string.toast_shoot_location_empty, Snackbar.LENGTH_LONG).show()
            return
        }

        val foundLocation = project.locations.find { it.name.equals(locationName, ignoreCase = true) }
        shootDay.location = foundLocation ?: LocationModel(name = locationName)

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

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
