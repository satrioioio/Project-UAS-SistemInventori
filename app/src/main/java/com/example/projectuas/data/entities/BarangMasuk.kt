package com.example.projectuas.data.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "barang_masuk",
    foreignKeys = [
        ForeignKey(
            entity = Barang::class,
            parentColumns = ["no_barang"],
            childColumns = ["no_barang"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class BarangMasuk(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val no_barang: String,
    val jumlah_masuk: Int,
    val tanggal_masuk: String
)
