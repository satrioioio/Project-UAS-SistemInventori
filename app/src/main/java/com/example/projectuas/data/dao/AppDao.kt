package com.example.projectuas.data.dao

import androidx.room.*
import com.example.projectuas.data.entities.Barang
import com.example.projectuas.data.entities.BarangKeluar
import com.example.projectuas.data.entities.BarangMasuk
import com.example.projectuas.data.entities.User

@Dao
interface AppDao {

    // --- USER QUERIES ---
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insertUser(user: User): Long

    @Query("SELECT * FROM users WHERE username = :username AND password = :password LIMIT 1")
    fun login(username: String, password: String): User?


    // --- BARANG QUERIES ---
    @Query("SELECT * FROM barang ORDER BY no_barang ASC")
    fun getAllBarang(): List<Barang>

    @Query("SELECT * FROM barang WHERE no_barang = :noBarang LIMIT 1")
    fun getBarangByNo(noBarang: String): Barang?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertBarang(barang: Barang): Long

    @Update
    fun updateBarang(barang: Barang): Int

    @Delete
    fun deleteBarang(barang: Barang): Int

    @Query("UPDATE barang SET stok = stok + :jumlah WHERE no_barang = :noBarang")
    fun tambahStok(noBarang: String, jumlah: Int): Int

    @Query("UPDATE barang SET stok = stok - :jumlah WHERE no_barang = :noBarang")
    fun kurangiStok(noBarang: String, jumlah: Int): Int


    // --- TRANSAKSI QUERIES ---
    @Insert
    fun insertBarangMasuk(barangMasuk: BarangMasuk): Long

    @Insert
    fun insertBarangKeluar(barangKeluar: BarangKeluar): Long


    // --- DASHBOARD AGGREGATION QUERIES ---
    @Query("SELECT COUNT(*) FROM barang")
    fun countTotalBarang(): Int

    @Query("SELECT COALESCE(SUM(jumlah_masuk), 0) FROM barang_masuk")
    fun sumTotalMasuk(): Int

    @Query("SELECT COALESCE(SUM(jumlah_keluar), 0) FROM barang_keluar")
    fun sumTotalKeluar(): Int
}
