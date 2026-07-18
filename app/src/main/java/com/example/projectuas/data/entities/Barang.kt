package com.example.projectuas.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "barang")
data class Barang(
    @PrimaryKey
    val no_barang: String,
    val nama_barang: String,
    val jenis_barang: String,
    val stok: Int,
    val satuan: String
) : Serializable
