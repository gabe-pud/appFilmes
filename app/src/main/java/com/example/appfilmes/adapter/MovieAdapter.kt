package com.example.appfilmes.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.appfilmes.R
import com.example.appfilmes.model.Movie

class MovieAdapter(
    private val onPlayClick: (Movie) -> Unit,
    private val onWatchedClick: (Movie) -> Unit,
    private val onDeleteClick: (Movie) -> Unit
) : ListAdapter<Movie, MovieAdapter.MovieViewHolder>(MovieDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_movie, parent, false)
        return MovieViewHolder(view)
    }

    override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
        val movie = getItem(position)
        holder.bind(movie)
    }

    inner class MovieViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvTitle: TextView = itemView.findViewById(R.id.tv_movie_title)
        private val tvStatus: TextView = itemView.findViewById(R.id.tv_movie_status)
        private val btnPlay: ImageButton = itemView.findViewById(R.id.btn_play)
        private val btnDelete: ImageButton = itemView.findViewById(R.id.btn_delete)
        private val cbWatched: CheckBox = itemView.findViewById(R.id.cb_watched)

        fun bind(movie: Movie) {
            tvTitle.text = movie.title
            tvStatus.text = if (movie.watched) "Já Assisti" else "Preciso Assistir"
            cbWatched.isChecked = movie.watched

            btnPlay.setOnClickListener { onPlayClick(movie) }
            cbWatched.setOnClickListener { onWatchedClick(movie) }
            btnDelete.setOnClickListener { onDeleteClick(movie) }
        }
    }

    class MovieDiffCallback : DiffUtil.ItemCallback<Movie>() {
        override fun areItemsTheSame(oldItem: Movie, newItem: Movie): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Movie, newItem: Movie): Boolean {
            return oldItem == newItem
        }
    }
}