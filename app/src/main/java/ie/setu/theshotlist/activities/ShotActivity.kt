package ie.setu.theshotlist.activities

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import ie.setu.theshotlist.R
import ie.setu.theshotlist.databinding.ActivityShotBinding
import ie.setu.theshotlist.main.MainApp
import ie.setu.theshotlist.models.ShotModel

class ShotActivity : AppCompatActivity() {

    private lateinit var binding: ActivityShotBinding
    var shot = ShotModel()
    lateinit var app: MainApp

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityShotBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbarAdd.title = title
        setSupportActionBar(binding.toolbarAdd)

        app = application as MainApp

        var update = false
        if (intent.hasExtra("shot_edit")) {
            update = true
            shot = intent.extras?.getParcelable("shot_edit")!!
            binding.shotName.setText(shot.name)
            binding.shotDescription.setText(shot.description)
            
            val sizeIndex = resources.getStringArray(R.array.shot_sizes).indexOf(shot.size)
            if (sizeIndex >= 0) {
                binding.shotSize.setSelection(sizeIndex)
            }
            
            val movementIndex = resources.getStringArray(R.array.shot_movements).indexOf(shot.movement)
            if (movementIndex >= 0) {
                binding.shotMovement.setSelection(movementIndex)
            }
            
            binding.btnAdd.setText(R.string.button_updateShot)
        }

        binding.btnAdd.setOnClickListener() {
            shot.name = binding.shotName.text.toString()
            shot.description = binding.shotDescription.text.toString()
            shot.size = binding.shotSize.selectedItem.toString()
            shot.movement = binding.shotMovement.selectedItem.toString()
            
            if (shot.name.isNotEmpty()) {
                if (update) {
                    app.shots.update(shot.copy())
                } else {
                    app.shots.create(shot.copy())
                }
                setResult(RESULT_OK)
                finish()
            } else {
                Snackbar.make(it, "Please Enter a Shot Name", Snackbar.LENGTH_LONG).show()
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
