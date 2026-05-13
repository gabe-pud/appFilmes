package com.example.appfilmes.view

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import com.example.appfilmes.R
import com.example.appfilmes.adapter.MovieAdapter
import com.example.appfilmes.database.AppDatabase
import com.example.appfilmes.model.Movie
import com.firebase.ui.auth.AuthUI
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import java.util.regex.Pattern

class MainActivity : AppCompatActivity() {

    private lateinit var adapter: MovieAdapter
    private val db by lazy { AppDatabase.getDatabase(this) }
    private val movieDao by lazy { db.movieDao() }
    private val auth by lazy { FirebaseAuth.getInstance() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupRecyclerView()

        findViewById<FloatingActionButton>(R.id.fab_add_movie).setOnClickListener {
            showAddMovieDialog()
        }

        observeMovies()
    }

    private fun setupRecyclerView() {
        adapter = MovieAdapter(
            onPlayClick = { movie ->
                val intent = Intent(this, PlayerActivity::class.java)
                intent.putExtra("VIDEO_ID", movie.videoId)
                startActivity(intent)
            },
            onWatchedClick = { movie ->
                lifecycleScope.launch {
                    movieDao.update(movie.copy(watched = !movie.watched))
                }
            },
            onDeleteClick = { movie ->
                showDeleteConfirmation(movie)
            }
        )
        findViewById<RecyclerView>(R.id.rv_movies).adapter = adapter
    }

    private fun showDeleteConfirmation(movie: Movie) {
        AlertDialog.Builder(this)
            .setTitle("Excluir Filme")
            .setMessage("Tem certeza que deseja excluir o filme \"${movie.title}\"?")
            .setPositiveButton("Excluir") { _, _ ->
                lifecycleScope.launch {
                    movieDao.delete(movie)
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun observeMovies() {
        val userId = auth.currentUser?.uid ?: return
        lifecycleScope.launch {
            movieDao.getAllMovies(userId).collect { movies ->
                adapter.submitList(movies)
            }
        }
    }

    private fun showAddMovieDialog() {
        val context = this
        val builder = AlertDialog.Builder(context)
        builder.setTitle("Adicionar Filme")

        val layout = LinearLayout(context)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(50, 40, 50, 10)

        val inputTitle = EditText(context)
        inputTitle.hint = "Título"
        layout.addView(inputTitle)

        val inputUrl = EditText(context)
        inputUrl.hint = "URL do YouTube"
        layout.addView(inputUrl)

        builder.setView(layout)

        builder.setPositiveButton("Adicionar") { _, _ ->
            val title = inputTitle.text.toString()
            val url = inputUrl.text.toString()
            val videoId = extractVideoId(url)

            if (title.isNotEmpty() && videoId != null) {
                val userId = auth.currentUser?.uid ?: ""
                val movie = Movie(title = title, youtubeUrl = url, videoId = videoId, userId = userId)
                lifecycleScope.launch {
                    movieDao.insert(movie)
                }
            } else {
                Toast.makeText(this, "Título ou URL inválida", Toast.LENGTH_SHORT).show()
            }
        }
        builder.setNegativeButton("Cancelar", null)
        builder.show()
    }

    private fun extractVideoId(ytUrl: String): String? {
        val pattern = "(?<=watch\\?v=|/videos/|embed/|youtu.be/|/v/|/e/|watch\\?v%3D|watch\\?feature=player_embedded&v=|%2Fvideos%2F|embed%2F|youtu.be%2F|%2Fv%2F)[^#&?\\n]*"
        val compiledPattern = Pattern.compile(pattern)
        val matcher = compiledPattern.matcher(ytUrl)
        val id = if (matcher.find()) matcher.group() else ytUrl
        return id.takeIf { it.length == 11 }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        
        val logoutItem = menu?.findItem(R.id.action_logout)
        logoutItem?.let {
            val s = android.text.SpannableString(it.title)
            s.setSpan(
                android.text.style.ForegroundColorSpan(android.graphics.Color.WHITE),
                0,
                s.length,
                0
            )
            it.title = s
        }

        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_logout -> {
                AuthUI.getInstance()
                    .signOut(this)
                    .addOnCompleteListener {
                        val intent = Intent(this, LoginActivity::class.java)
                        startActivity(intent)
                        finish()
                    }
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
