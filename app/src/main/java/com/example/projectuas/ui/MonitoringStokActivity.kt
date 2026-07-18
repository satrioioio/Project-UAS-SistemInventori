package com.example.projectuas.ui

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.projectuas.R
import com.example.projectuas.data.AppDatabase
import com.example.projectuas.ui.adapter.MonitoringAdapter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MonitoringStokActivity : AppCompatActivity() {

    private lateinit var rvMonitoring: RecyclerView
    private lateinit var tvEmpty: TextView
    private lateinit var adapter: MonitoringAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_monitoring_stok)

        rvMonitoring = findViewById(R.id.rvMonitoring)
        tvEmpty = findViewById(R.id.tvEmpty)

        rvMonitoring.layoutManager = LinearLayoutManager(this)
        adapter = MonitoringAdapter(emptyList())
        rvMonitoring.adapter = adapter

        loadMonitoringData()
    }

    private fun loadMonitoringData() {
        val database = AppDatabase.getDatabase(this)
        val dao = database.appDao()

        lifecycleScope.launch(Dispatchers.IO) {
            val list = dao.getAllBarang()
            withContext(Dispatchers.Main) {
                if (list.isEmpty()) {
                    tvEmpty.visibility = View.VISIBLE
                    rvMonitoring.visibility = View.GONE
                } else {
                    tvEmpty.visibility = View.GONE
                    rvMonitoring.visibility = View.VISIBLE
                    adapter.updateData(list)
                }
            }
        }
    }
}
