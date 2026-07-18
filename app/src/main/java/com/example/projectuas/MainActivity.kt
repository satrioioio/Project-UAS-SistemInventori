package com.example.projectuas

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.projectuas.data.AppDatabase
import com.example.projectuas.ui.BarangKeluarActivity
import com.example.projectuas.ui.BarangMasukActivity
import com.example.projectuas.ui.LoginActivity
import com.example.projectuas.ui.ManageBarangActivity
import com.example.projectuas.ui.MonitoringStokActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var tvUserSession: TextView
    private lateinit var tvTotalBarang: TextView
    private lateinit var tvBarangMasuk: TextView
    private lateinit var tvBarangKeluar: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Verifikasi apakah user sudah login
        val sharedPref = getSharedPreferences("user_session", Context.MODE_PRIVATE)
        val username = sharedPref.getString("username", null)
        val role = sharedPref.getString("role", null)

        if (username == null || role == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        // Inisialisasi View
        tvUserSession = findViewById(R.id.tvUserSession)
        tvTotalBarang = findViewById(R.id.tvTotalBarang)
        tvBarangMasuk = findViewById(R.id.tvBarangMasuk)
        tvBarangKeluar = findViewById(R.id.tvBarangKeluar)

        tvUserSession.text = "User: $username | Role: $role"

        // Setup tombol navigasi
        findViewById<Button>(R.id.btnManageBarang).setOnClickListener {
            startActivity(Intent(this, ManageBarangActivity::class.java))
        }

        findViewById<Button>(R.id.btnBarangMasuk).setOnClickListener {
            startActivity(Intent(this, BarangMasukActivity::class.java))
        }

        findViewById<Button>(R.id.btnBarangKeluar).setOnClickListener {
            startActivity(Intent(this, BarangKeluarActivity::class.java))
        }

        findViewById<Button>(R.id.btnMonitoringStok).setOnClickListener {
            startActivity(Intent(this, MonitoringStokActivity::class.java))
        }

        findViewById<Button>(R.id.btnLogout).setOnClickListener {
            val editor = sharedPref.edit()
            editor.clear()
            editor.apply()

            Toast.makeText(this, "Logout Berhasil!", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        updateDashboardStatistics()
    }

    private fun updateDashboardStatistics() {
        val database = AppDatabase.getDatabase(this)
        val dao = database.appDao()

        lifecycleScope.launch(Dispatchers.IO) {
            val totalBarang = dao.countTotalBarang()
            val totalMasuk = dao.sumTotalMasuk()
            val totalKeluar = dao.sumTotalKeluar()

            withContext(Dispatchers.Main) {
                tvTotalBarang.text = totalBarang.toString()
                tvBarangMasuk.text = totalMasuk.toString()
                tvBarangKeluar.text = totalKeluar.toString()
            }
        }
    }
}