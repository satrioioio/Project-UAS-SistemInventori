package com.example.projectuas.ui

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.projectuas.R
import com.example.projectuas.data.AppDatabase
import com.example.projectuas.data.entities.Barang
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AddEditBarangActivity : AppCompatActivity() {

    private lateinit var tvFormTitle: TextView
    private lateinit var etNoBarang: TextInputEditText
    private lateinit var etNamaBarang: TextInputEditText
    private lateinit var etJenisBarang: TextInputEditText
    private lateinit var etStok: TextInputEditText
    private lateinit var spinnerSatuan: Spinner
    private lateinit var btnSimpan: Button
    private lateinit var btnBatal: Button
    private lateinit var inputLayoutNoBarang: TextInputLayout
    private lateinit var inputLayoutStok: TextInputLayout

    private var editingBarang: Barang? = null
    private val satuanOptions = listOf("Pack", "Bal", "Kg", "Lusin")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit_barang)

        // Inisialisasi View
        tvFormTitle = findViewById(R.id.tvFormTitle)
        etNoBarang = findViewById(R.id.etNoBarang)
        etNamaBarang = findViewById(R.id.etNamaBarang)
        etJenisBarang = findViewById(R.id.etJenisBarang)
        etStok = findViewById(R.id.etStok)
        spinnerSatuan = findViewById(R.id.spinnerSatuan)
        btnSimpan = findViewById(R.id.btnSimpan)
        btnBatal = findViewById(R.id.btnBatal)
        inputLayoutNoBarang = findViewById(R.id.inputLayoutNoBarang)
        inputLayoutStok = findViewById(R.id.inputLayoutStok)

        // Setup Spinner Adapter
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, satuanOptions)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerSatuan.adapter = spinnerAdapter

        // Check if editing mode
        editingBarang = intent.getSerializableExtra("EXTRA_BARANG") as? Barang

        if (editingBarang != null) {
            // EDIT MODE
            val barang = editingBarang!!
            tvFormTitle.text = "Edit Data Barang"
            etNoBarang.setText(barang.no_barang)
            etNoBarang.isEnabled = false // No barang tidak boleh diubah
            inputLayoutNoBarang.helperText = "No barang tidak dapat diubah"

            etNamaBarang.setText(barang.nama_barang)
            etJenisBarang.setText(barang.jenis_barang)
            etStok.setText(barang.stok.toString())
            inputLayoutStok.hint = "Stok saat ini"

            val selectedIndex = satuanOptions.indexOf(barang.satuan)
            if (selectedIndex != -1) {
                spinnerSatuan.setSelection(selectedIndex)
            }
        } else {
            // ADD MODE
            tvFormTitle.text = "Tambah Data Barang"
            etNoBarang.isEnabled = true
            inputLayoutStok.hint = "Stok Awal"
        }

        btnSimpan.setOnClickListener {
            saveBarang()
        }

        btnBatal.setOnClickListener {
            finish()
        }
    }

    private fun saveBarang() {
        val noBarang = etNoBarang.text.toString().trim()
        val namaBarang = etNamaBarang.text.toString().trim()
        val jenisBarang = etJenisBarang.text.toString().trim()
        val stokStr = etStok.text.toString().trim()
        val satuan = spinnerSatuan.selectedItem.toString()

        if (noBarang.isEmpty() || namaBarang.isEmpty() || jenisBarang.isEmpty() || stokStr.isEmpty()) {
            Toast.makeText(this, "Semua field harus diisi!", Toast.LENGTH_SHORT).show()
            return
        }

        val stok = stokStr.toIntOrNull()
        if (stok == null || stok < 0) {
            Toast.makeText(this, "Stok harus berupa angka positif!", Toast.LENGTH_SHORT).show()
            return
        }

        val database = AppDatabase.getDatabase(this)
        val dao = database.appDao()

        lifecycleScope.launch(Dispatchers.IO) {
            if (editingBarang == null) {
                // ADD MODE: Cek duplikasi no_barang
                val existing = dao.getBarangByNo(noBarang)
                if (existing != null) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@AddEditBarangActivity, "No Barang sudah digunakan!", Toast.LENGTH_SHORT).show()
                    }
                    return@launch
                }

                val newBarang = Barang(
                    no_barang = noBarang,
                    nama_barang = namaBarang,
                    jenis_barang = jenisBarang,
                    stok = stok,
                    satuan = satuan
                )
                dao.insertBarang(newBarang)
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@AddEditBarangActivity, "Barang berhasil disimpan!", Toast.LENGTH_SHORT).show()
                    finish()
                }
            } else {
                // EDIT MODE
                val updatedBarang = Barang(
                    no_barang = noBarang,
                    nama_barang = namaBarang,
                    jenis_barang = jenisBarang,
                    stok = stok,
                    satuan = satuan
                )
                dao.updateBarang(updatedBarang)
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@AddEditBarangActivity, "Data barang berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
        }
    }
}
