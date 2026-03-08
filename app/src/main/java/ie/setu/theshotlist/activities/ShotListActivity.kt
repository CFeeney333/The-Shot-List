package ie.setu.theshotlist.activities

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.ArrayAdapter
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import ie.setu.theshotlist.R
import ie.setu.theshotlist.adapters.ShotAdapter
import ie.setu.theshotlist.adapters.ShotListener
import ie.setu.theshotlist.databinding.ActivityShotListBinding
import ie.setu.theshotlist.main.MainApp
import ie.setu.theshotlist.models.ShotModel
import java.util.*
import androidx.core.view.isGone
import com.google.android.material.textfield.MaterialAutoCompleteTextView

class ShotListActivity : AppCompatActivity(), ShotListener {

    lateinit var app: MainApp
    private lateinit var binding: ActivityShotListBinding
    private var currentSearchText: String = ""

    override fun onShotClick(shot: ShotModel) {
        val launcherIntent = Intent(this, ShotActivity::class.java)
        launcherIntent.putExtra("shot_edit", shot)
        getClickResult.launch(launcherIntent)
    }

    override fun onDeleteClick(shot: ShotModel) {
        app.shots.delete(shot)
        applyFilters()
    }

    private val getClickResult =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) {
            if (it.resultCode == RESULT_OK) {
                applyFilters()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityShotListBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.toolbar.title = title
        setSupportActionBar(binding.toolbar)

        app = application as MainApp

        val layoutManager = LinearLayoutManager(this)
        binding.recyclerView.layoutManager = layoutManager
        binding.recyclerView.adapter = ShotAdapter(app.shots.findAll(), this)
    }

    override fun onResume() {
        super.onResume()
        setupFilters()
        applyFilters()
    }

    private fun setupFilters() {
        val shotSizes = resources.getStringArray(R.array.shot_sizes)
        val sizeAdapter = ArrayAdapter(this, R.layout.shot_dropdown_item, shotSizes)
        binding.spinnerSizeFilter.setAdapter(sizeAdapter)
        // Ensure the text is set without filtering the adapter list
        if (binding.spinnerSizeFilter.text.isEmpty()) {
            binding.spinnerSizeFilter.setText("-", false)
        }
        binding.spinnerSizeFilter.setOnItemClickListener { _, _, _, _ -> applyFilters() }

        val shotMovements = resources.getStringArray(R.array.shot_movements)
        val movementAdapter = ArrayAdapter(this, R.layout.shot_dropdown_item, shotMovements)
        binding.spinnerMovementFilter.setAdapter(movementAdapter)
        // Ensure the text is set without filtering the adapter list
        if (binding.spinnerMovementFilter.text.isEmpty()) {
            binding.spinnerMovementFilter.setText("-", false)
        }
        binding.spinnerMovementFilter.setOnItemClickListener { _, _, _, _ -> applyFilters() }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        val searchItem = menu.findItem(R.id.item_search)
        val searchView = searchItem.actionView as SearchView

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                currentSearchText = newText ?: ""
                applyFilters()
                return true
            }
        })

        return super.onCreateOptionsMenu(menu)
    }

    private fun applyFilters() {
        val selectedSize = binding.spinnerSizeFilter.text.toString()
        val selectedMovement = binding.spinnerMovementFilter.text.toString()
        
        val allShots = app.shots.findAll()
        val filteredList = ArrayList<ShotModel>()

        for (shot in allShots) {
            val matchesSearch = shot.name.lowercase(Locale.getDefault())
                .contains(currentSearchText.lowercase(Locale.getDefault()))
            
            val matchesSize = selectedSize == "-" || selectedSize.isEmpty() || shot.size == selectedSize
            val matchesMovement = selectedMovement == "-" || selectedMovement.isEmpty() || shot.movement == selectedMovement

            if (matchesSearch && matchesSize && matchesMovement) {
                filteredList.add(shot)
            }
        }
        
        (binding.recyclerView.adapter as ShotAdapter).filterList(filteredList)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.item_add -> {
                val launcherIntent = Intent(this, ShotActivity::class.java)
                getResult.launch(launcherIntent)
            }
            R.id.item_filter -> {
                toggleFilters()
            }
            R.id.item_deleteAll -> {
                showDeleteAllConfirmationDialog()
            }
        }
        return super.onOptionsItemSelected(item)
    }

    private fun toggleFilters() {
        if (binding.filterLayout.isGone) {
            binding.filterLayout.visibility = View.VISIBLE
        } else {
            binding.filterLayout.visibility = View.GONE
            binding.spinnerSizeFilter.setText("-", false)
            binding.spinnerMovementFilter.setText("-", false)
            applyFilters()
        }
    }

    private fun showDeleteAllConfirmationDialog() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle(R.string.dialog_title_delete_all)
        builder.setMessage(R.string.dialog_message_delete_all)
        builder.setPositiveButton(R.string.dialog_positive_delete) { _, _ ->
            app.shots.deleteAll()
            applyFilters()
        }
        builder.setNegativeButton(R.string.dialog_negative_cancel, null)
        builder.show()
    }

    private val getResult =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) {
            if (it.resultCode == RESULT_OK) {
                applyFilters()
            }
        }
}
