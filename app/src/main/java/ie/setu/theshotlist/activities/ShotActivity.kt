package ie.setu.theshotlist.activities

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import ie.setu.theshotlist.R
import ie.setu.theshotlist.databinding.ActivityShotBinding
import ie.setu.theshotlist.main.MainApp
import ie.setu.theshotlist.models.SceneModel
import ie.setu.theshotlist.models.ShotModel

class ShotActivity : AppCompatActivity() {

    private lateinit var binding: ActivityShotBinding
    var shot = ShotModel()
    var scene = SceneModel()
    lateinit var app: MainApp

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityShotBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbarAdd.title = title
        setSupportActionBar(binding.toolbarAdd)

        app = application as MainApp

        if (intent.hasExtra("scene")) {
            scene = intent.extras?.getParcelable("scene")!!
        }

        // Setup Dropdowns
        val shotSizes = resources.getStringArray(R.array.shot_sizes)
        val sizeAdapter = ArrayAdapter(this, R.layout.shot_dropdown_item, shotSizes)
        binding.shotSize.setAdapter(sizeAdapter)

        val shotMovements = resources.getStringArray(R.array.shot_movements)
        val movementAdapter = ArrayAdapter(this, R.layout.shot_dropdown_item, shotMovements)
        binding.shotMovement.setAdapter(movementAdapter)

        // Set Defaults for new shot
        binding.shotSize.setText("-", false)
        binding.shotMovement.setText("-", false)

        var update = false
        if (intent.hasExtra("shot_edit")) {
            update = true
            shot = intent.extras?.getParcelable("shot_edit")!!
            binding.shotName.setText(shot.name)
            binding.shotDescription.setText(shot.description)
            binding.shotSize.setText(shot.size, false) // `false` prevents dropdown from showing on load
            binding.shotMovement.setText(shot.movement, false)
            binding.btnAdd.setText(R.string.button_updateShot)
        }

        binding.btnAdd.setOnClickListener() {
            shot.name = binding.shotName.text.toString()
            shot.description = binding.shotDescription.text.toString()
            shot.size = binding.shotSize.text.toString()
            shot.movement = binding.shotMovement.text.toString()
            
            if (shot.name.isNotEmpty()) {
                if (update) {
                    val index = scene.shots.indexOfFirst { it.id == shot.id }
                    if (index != -1) {
                        scene.shots[index] = shot.copy()
                    }
                } else {
                    shot.id = System.currentTimeMillis() // Simple ID generation
                    scene.shots.add(shot.copy())
                }
                app.scenes.update(scene)
                setResult(RESULT_OK)
                finish()
            } else {
                Snackbar.make(it, R.string.toast_shotNameEmpty, Snackbar.LENGTH_LONG).show()
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_shot, menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.item_cancel -> {
                finish()
            }
        }
        return super.onOptionsItemSelected(item)
    }
}
