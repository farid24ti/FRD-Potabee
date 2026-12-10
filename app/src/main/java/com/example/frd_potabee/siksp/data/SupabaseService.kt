package com.example.frd_potabee.siksp.data

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

interface SupabaseService {

    // ===== USERS: Register -> INSERT =====
    @Headers("Prefer: return=minimal")
    @POST("users")
    suspend fun registerUser(@Body user: UserRequest): Response<Unit>

    // ===== SIMPANAN =====
    // READ   : ambil semua simpanan milik username tertentu
    @GET("simpanan?select=*&order=id.desc")
    suspend fun getSimpanan(@Query("username") username: String): Response<List<Simpanan>>

    // CREATE : tambah simpanan
    @Headers("Prefer: return=minimal")
    @POST("simpanan")
    suspend fun tambahSimpanan(@Body data: Simpanan): Response<Unit>

    // UPDATE : ubah simpanan berdasarkan id
    @Headers("Prefer: return=minimal")
    @PATCH("simpanan")
    suspend fun ubahSimpanan(@Query("id") id: String, @Body data: Simpanan): Response<Unit>

    // DELETE : hapus simpanan berdasarkan id
    @DELETE("simpanan")
    suspend fun hapusSimpanan(@Query("id") id: String): Response<Unit>

    // ===== PINJAMAN =====
    // READ
    @GET("pinjaman?select=*&order=id.desc")
    suspend fun getPinjaman(@Query("username") username: String): Response<List<Pinjaman>>

    // CREATE
    @Headers("Prefer: return=minimal")
    @POST("pinjaman")
    suspend fun tambahPinjaman(@Body data: Pinjaman): Response<Unit>

    // UPDATE
    @Headers("Prefer: return=minimal")
    @PATCH("pinjaman")
    suspend fun ubahPinjaman(@Query("id") id: String, @Body data: Pinjaman): Response<Unit>

    // DELETE
    @DELETE("pinjaman")
    suspend fun hapusPinjaman(@Query("id") id: String): Response<Unit>
}