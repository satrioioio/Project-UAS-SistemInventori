package com.example.projectuas.data.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "barang_keluar",
    foreignKeys = [
        ForeignKey(
            entity = Barang::class,
            parentColumns = ["no_barang"],
            childColumns = ["no_barang"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class BarangKeluar(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val no_barang: String,
    val jumlah_keluar: Int,
    val status: String, // 'Terjual' atau 'Rusak'
    val tanggal_keluar: String
)
