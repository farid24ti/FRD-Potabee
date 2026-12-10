package com.example.frd_potabee.siksp.data

import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object SupabaseClient {

    // GANTI dengan Project URL Anda (tetap diakhiri /rest/v1/)
    private const val BASE_URL = "https://fxwqecwysfrxmtjalqox.supabase.co/rest/v1/"

    // GANTI dengan Publishable key Anda
    private const val API_KEY = "sb_publishable_zGTmssRt4Cp00z4_eCHDhg_MK9PZtyi"

    // Setiap request otomatis diberi header apikey
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .addHeader("apikey", API_KEY)
                .build()
            chain.proceed(request)
        }
        .build()

    val service: SupabaseService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SupabaseService::class.java)
    }
}

// Pesan singkat saat server menolak permintaan
fun Response<*>.pesanGagal(): String = when (code()) {
    409 -> "Data tidak dapat disimpan. Pastikan akun Anda sudah terdaftar di database."
    401, 403 -> "Akses ditolak. Periksa API key dan pengaturan RLS di Supabase."
    404 -> "Tabel tidak ditemukan. Periksa alamat dan nama tabel."
    else -> "Terjadi kesalahan (kode ${code()})."
}