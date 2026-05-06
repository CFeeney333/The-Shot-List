package ie.setu.theshotlist.activities

import android.content.Intent
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import ie.setu.theshotlist.R
import ie.setu.theshotlist.adapters.CastAdapter
import ie.setu.theshotlist.adapters.CastListener
import ie.setu.theshotlist.databinding.ActivityCastListBinding
import ie.setu.theshotlist.main.MainApp
import ie.setu.theshotlist.models.CastModel
import ie.setu.theshotlist.models.ProjectModel

class CastListActivity : AppCompatActivity(), CastListener {

    lateinit var app: MainApp
    private lateinit var binding: ActivityCastListBinding
    private var project = ProjectModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCastListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        app = application as MainApp

        if (intent.hasExtra("project_id")) {
            val projectId = intent.getLongExtra("project_id", 0L)
            project = app.projects.findById(projectId)!!
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        val layoutManager = LinearLayoutManager(this)
        binding.recyclerView.layoutManager = layoutManager
        
        updateUI()

        binding.fab.setOnClickListener {
            val launcherIntent = Intent(this, CastActivity::class.java)
            launcherIntent.putExtra("project", project)
            getResult.launch(launcherIntent)
        }
    }

    private fun updateUI() {
        binding.toolbarSubtitle.text = project.title
        binding.statBar.text = getString(R.string.label_cast_count, project.cast.size)
        binding.recyclerView.adapter = CastAdapter(project.cast, this)
    }

    override fun onCastClick(cast: CastModel) {
        val launcherIntent = Intent(this, CastActivity::class.java)
        launcherIntent.putExtra("cast_edit", cast)
        launcherIntent.putExtra("project", project)
        getResult.launch(launcherIntent)
    }

    private val getResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            if (it.resultCode == RESULT_OK) {
                project = app.projects.findById(project.id)!!
                updateUI()
            }
        }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
