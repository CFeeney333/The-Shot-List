package ie.setu.theshotlist.activities

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import ie.setu.theshotlist.R
import ie.setu.theshotlist.adapters.ShotAdapter
import ie.setu.theshotlist.adapters.ShotListener
import ie.setu.theshotlist.databinding.ActivityShotListBinding
import ie.setu.theshotlist.main.MainApp
import ie.setu.theshotlist.models.ShotModel

class ShotListActivity : AppCompatActivity(), ShotListener {

    lateinit var app: MainApp
    private lateinit var binding: ActivityShotListBinding

    override fun onShotClick(shot: ShotModel) {
        val launcherIntent = Intent(this, ShotActivity::class.java)
        launcherIntent.putExtra("shot_edit", shot)
        getClickResult.launch(launcherIntent)
    }

    override fun onDeleteClick(shot: ShotModel) {
        app.shots.delete(shot)
        binding.recyclerView.adapter?.notifyDataSetChanged()
    }

    private val getClickResult =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) {
            if (it.resultCode == RESULT_OK) {
                (binding.recyclerView.adapter)?.notifyItemRangeChanged(0, app.shots.findAll().size)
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

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.item_add -> {
                val launcherIntent = Intent(this, ShotActivity::class.java)
                getResult.launch(launcherIntent)
            }
        }
        return super.onOptionsItemSelected(item)
    }

    private val getResult =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) {
            if (it.resultCode == RESULT_OK) {
                (binding.recyclerView.adapter)?.notifyItemRangeChanged(0,app.shots.findAll().size)
            }
        }
}
