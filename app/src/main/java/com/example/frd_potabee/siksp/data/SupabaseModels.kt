package com.example.frd_potabee.siksp.data

import com.google.gson.annotations.SerializedName

// ===== Tabel users =====
data class UserRequest(
    val nama: String,
    val email: String,
    val username: String,
    val password: String
)

// ===== Tabel simpanan =====
data class Simpanan(
    val id: Long? = null,
    val username: String? = null,
    val jenis: String? = null,
    val jumlah: Long? = null,
    val keterangan: String? = null,
    @SerializedName("created_at") val createdAt: String? = null
)

// ===== Tabel pinjaman =====
data class Pinjaman(
    val id: Long? = null,
    val username: String? = null,
    val jumlah: Long? = null,
    val tenor: Int? = null,
    val tujuan: String? = null,
    val status: String? = null,
    @SerializedName("created_at") val createdAt: String? = null
)