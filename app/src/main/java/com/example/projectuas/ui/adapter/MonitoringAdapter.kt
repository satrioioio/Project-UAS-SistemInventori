package com.example.projectuas.ui.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.projectuas.R
import com.example.projectuas.data.entities.Barang

class MonitoringAdapter(
    private var items: List<Barang>
) : RecyclerView.Adapter<MonitoringAdapter.MonitoringViewHolder>() {

    class MonitoringViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNamaBarang: TextView = itemView.findViewById(R.id.tvNamaBarang)
        val tvNoBarang: TextView = itemView.findViewById(R.id.tvNoBarang)
        val tvJenisBarang: TextView = itemView.findViewById(R.id.tvJenisBarang)
        val tvStok: TextView = itemView.findViewById(R.id.tvStok)
        val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MonitoringViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_monitoring, parent, false)
        return MonitoringViewHolder(view)
    }

    override fun onBindViewHolder(holder: MonitoringViewHolder, position: Int) {
        val item = items[position]
        holder.tvNamaBarang.text = item.nama_barang
        holder.tvNoBarang.text = item.no_barang
        holder.tvJenisBarang.text = "Jenis: ${item.jenis_barang}"
        holder.tvStok.text = "${item.stok} ${item.satuan}"

        // Mengatur status stok dinamis (stok <= 10 dianggap hampir habis sesuai program teman Anda)
        if (item.stok <= 10) {
            holder.tvStatus.text = "Hampir Habis"
            holder.tvStatus.setBackgroundColor(Color.parseColor("#dc3545")) // Merah
            holder.tvStatus.setTextColor(Color.WHITE)
        } else {
            holder.tvStatus.text = "Aman"
            holder.tvStatus.setBackgroundColor(Color.parseColor("#28a745")) // Hijau
            holder.tvStatus.setTextColor(Color.WHITE)
        }
    }

    override fun getItemCount(): Int = items.size

    fun updateData(newItems: List<Barang>) {
        items = newItems
        notifyDataSetChanged()
    }
}
