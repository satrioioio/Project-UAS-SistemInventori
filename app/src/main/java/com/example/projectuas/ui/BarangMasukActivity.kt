package com.example.projectuas.ui

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.projectuas.R
import com.example.projectuas.data.AppDatabase
import com.example.projectuas.data.entities.Barang
import com.example.projectuas.data.entities.BarangMasuk
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*

class BarangMasukActivity : AppCompatActivity() {

    private lateinit var spinnerBarang: Spinner
    private lateinit var etJumlah: TextInputEditText
    private lateinit var btnSimpan: Button
    private lateinit var btnBatal: Button

    private var listBarang: List<Barang> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_barang_masuk)

        spinnerBarang = findViewById(R.id.spinnerBarang)
        etJumlah = findViewById(R.id.etJumlah)
        btnSimpan = findViewById(R.id.btnSimpan)
        btnBatal = findViewById(R.id.btnBatal)

        loadBarangList()

        btnSimpan.setOnClickListener {
            saveTransaksiMasuk()
        }

        btnBatal.setOnClickListener {
            finish()
        }
    }

    private fun loadBarangList() {
        val database = AppDatabase.getDatabase(this)
        val dao = database.appDao()

        lifecycleScope.launch(Dispatchers.IO) {
            listBarang = dao.getAllBarang()
            val barangNames = listBarang.map { "${it.nama_barang} (Stok: ${it.stok} ${it.satuan})" }

            withContext(Dispatchers.Main) {
                if (barangNames.isEmpty()) {
                    Toast.makeText(this@BarangMasukActivity, "Harap tambah data master barang terlebih dahulu!", Toast.LENGTH_LONG).show()
                    finish()
                    return@withContext
                }
                val adapter = ArrayAdapter(this@BarangMasukActivity, android.R.layout.simple_spinner_item, barangNames)
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                spinnerBarang.adapter = adapter
            }
        }
    }

    private fun saveTransaksiMasuk() {
        if (listBarang.isEmpty() || spinnerBarang.selectedItemPosition == -1) {
            return
        }

        val selectedBarang = listBarang[spinnerBarang.selectedItemPosition]
        val jumlahStr = etJumlah.text.toString().trim()

        if (jumlahStr.isEmpty()) {
            Toast.makeText(this, "Jumlah masuk tidak boleh kosong!", Toast.LENGTH_SHORT).show()
            return
        }

        val jumlah = jumlahStr.toIntOrNull()
        if (jumlah == null || jumlah <= 0) {
            Toast.makeText(this, "Jumlah masuk harus lebih besar dari 0!", Toast.LENGTH_SHORT).show()
            return
        }

        val database = AppDatabase.getDatabase(this)
        val dao = database.appDao()
        val formattedDate = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date())

        lifecycleScope.launch(Dispatchers.IO) {
            // Update stok barang
            dao.tambahStok(selectedBarang.no_barang, jumlah)

            // Simpan log transaksi masuk
            val logMasuk = BarangMasuk(
                no_barang = selectedBarang.no_barang,
                jumlah_masuk = jumlah,
                tanggal_masuk = formattedDate
            )
            dao.insertBarangMasuk(logMasuk)

            withContext(Dispatchers.Main) {
                Toast.makeText(this@BarangMasukActivity, "Transaksi barang masuk berhasil dicatat!", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }
}
