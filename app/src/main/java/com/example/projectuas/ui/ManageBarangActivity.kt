package com.example.projectuas.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.projectuas.R
import com.example.projectuas.data.AppDatabase
import com.example.projectuas.data.entities.Barang
import com.example.projectuas.ui.adapter.BarangAdapter
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ManageBarangActivity : AppCompatActivity() {

    private lateinit var rvBarang: RecyclerView
    private lateinit var tvEmpty: TextView
    private lateinit var tvUserRoleInfo: TextView
    private lateinit var fabAddBarang: FloatingActionButton
    private lateinit var adapter: BarangAdapter
    private var isPemilik = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_barang)

        // Ambil data session
        val sharedPref = getSharedPreferences("user_session", Context.MODE_PRIVATE)
        val username = sharedPref.getString("username", "") ?: ""
        val role = sharedPref.getString("role", "") ?: ""
        isPemilik = (role == "pemilik")

        // Inisialisasi View
        tvUserRoleInfo = findViewById(R.id.tvUserRoleInfo)
        tvEmpty = findViewById(R.id.tvEmpty)
        rvBarang = findViewById(R.id.rvBarang)
        fabAddBarang = findViewById(R.id.fabAddBarang)

        tvUserRoleInfo.text = "User: $username | Role: $role"

        // FAB Visibility
        if (isPemilik) {
            fabAddBarang.visibility = View.VISIBLE
            fabAddBarang.setOnClickListener {
                startActivity(Intent(this, AddEditBarangActivity::class.java))
            }
        } else {
            fabAddBarang.visibility = View.GONE
        }

        // Setup RecyclerView
        rvBarang.layoutManager = LinearLayoutManager(this)
        adapter = BarangAdapter(emptyList(), isPemilik,
            onEditClick = { barang ->
                val intent = Intent(this, AddEditBarangActivity::class.java)
                intent.putExtra("EXTRA_BARANG", barang)
                startActivity(intent)
            },
            onDeleteClick = { barang ->
                confirmDelete(barang)
            }
        )
        rvBarang.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }

    private fun loadData() {
        val database = AppDatabase.getDatabase(this)
        val dao = database.appDao()

        lifecycleScope.launch(Dispatchers.IO) {
            val list = dao.getAllBarang()
            withContext(Dispatchers.Main) {
                if (list.isEmpty()) {
                    tvEmpty.visibility = View.VISIBLE
                    rvBarang.visibility = View.GONE
                } else {
                    tvEmpty.visibility = View.GONE
                    rvBarang.visibility = View.VISIBLE
                    adapter.updateData(list)
                }
            }
        }
    }

    private fun confirmDelete(barang: Barang) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Barang")
            .setMessage("Yakin ingin menghapus ${barang.nama_barang}?")
            .setPositiveButton("Hapus") { _, _ ->
                val database = AppDatabase.getDatabase(this)
                val dao = database.appDao()

                lifecycleScope.launch(Dispatchers.IO) {
                    dao.deleteBarang(barang)
                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@ManageBarangActivity, "Barang berhasil dihapus!", Toast.LENGTH_SHORT).show()
                        loadData()
                    }
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}
