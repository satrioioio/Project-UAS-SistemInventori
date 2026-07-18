package com.example.projectuas.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.projectuas.R
import com.example.projectuas.data.entities.Barang

class BarangAdapter(
    private var items: List<Barang>,
    private val isPemilik: Boolean,
    private val onEditClick: (Barang) -> Unit,
    private val onDeleteClick: (Barang) -> Unit
) : RecyclerView.Adapter<BarangAdapter.BarangViewHolder>() {

    class BarangViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNoBarang: TextView = itemView.findViewById(R.id.tvNoBarang)
        val tvNamaBarang: TextView = itemView.findViewById(R.id.tvNamaBarang)
        val tvJenisBarang: TextView = itemView.findViewById(R.id.tvJenisBarang)
        val tvStok: TextView = itemView.findViewById(R.id.tvStok)
        val layoutActions: LinearLayout = itemView.findViewById(R.id.layoutActions)
        val btnEdit: Button = itemView.findViewById(R.id.btnEdit)
        val btnDelete: Button = itemView.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BarangViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_barang, parent, false)
        return BarangViewHolder(view)
    }

    override fun onBindViewHolder(holder: BarangViewHolder, position: Int) {
        val item = items[position]
        holder.tvNoBarang.text = item.no_barang
        holder.tvNamaBarang.text = item.nama_barang
        holder.tvJenisBarang.text = "Jenis: ${item.jenis_barang}"
        holder.tvStok.text = "Stok: ${item.stok} ${item.satuan}"

        // Sembunyikan aksi jika bukan pemilik
        if (isPemilik) {
            holder.layoutActions.visibility = View.VISIBLE
            holder.btnEdit.setOnClickListener { onEditClick(item) }
            holder.btnDelete.setOnClickListener { onDeleteClick(item) }
        } else {
            holder.layoutActions.visibility = View.GONE
        }
    }

    override fun getItemCount(): Int = items.size

    fun updateData(newItems: List<Barang>) {
        items = newItems
        notifyDataSetChanged()
    }
}
