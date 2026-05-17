package com.example.studysprint.ui

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.studysprint.data.SessionEntity
import com.example.studysprint.databinding.ItemSessionBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SessionAdapter : RecyclerView.Adapter<SessionAdapter.VH>() {

    private val items = mutableListOf<SessionEntity>()

    @SuppressLint("NotifyDataSetChanged")
    fun submit(list: List<SessionEntity>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemSessionBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class VH(private val binding: ItemSessionBinding) : RecyclerView.ViewHolder(binding.root) {

        @SuppressLint("SetTextI18n")
        fun bind(s: SessionEntity) {
            binding.tvActivity.text = s.activityName

            val minutes = s.completedSeconds / 60
            val status = if (s.completed) "Completed" else "Stopped"

            val dateText = formatDate(s.finishedAtEpochMs)

            binding.tvDetails.text = "$minutes min • $status • $dateText"
        }

        private fun formatDate(epochMs: Long): String {
            val df = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
            return df.format(Date(epochMs))
        }
    }
}