package com.example.frd_potabee.siksp

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.os.Environment
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import java.io.File

object FotoProfil {

    // Folder foto khusus aplikasi (tidak perlu izin penyimpanan)
    private fun folder(context: Context): File? =
        context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)

    // Mengubah username menjadi nama file yang aman
    private fun namaAman(username: String): String =
        username.replace(Regex("[^A-Za-z0-9_-]"), "_")

    // File foto profil final milik satu pengguna
    fun fileFoto(context: Context, username: String): File? =
        folder(context)?.let { File(it, "profil_${namaAman(username)}.jpg") }

    // File sementara tempat kamera menyimpan hasil jepretan
    fun fileSementara(context: Context, username: String): File? =
        folder(context)?.let { File(it, "profil_${namaAman(username)}_baru.jpg") }

    // Membaca foto menjadi Bitmap: diperkecil dan diputar sesuai orientasi
    fun muatBitmap(file: File?, ukuran: Int = 600): Bitmap? {
        if (file == null || !file.exists() || file.length() == 0L) return null

        // 1. Baca ukuran asli foto tanpa memuat gambarnya
        val batas = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, batas)
        if (batas.outWidth <= 0) return null

        // 2. Perkecil agar hemat memori
        var skala = 1
        while (batas.outWidth / (skala * 2) >= ukuran &&
            batas.outHeight / (skala * 2) >= ukuran
        ) {
            skala *= 2
        }
        val opsi = BitmapFactory.Options().apply { inSampleSize = skala }
        val bitmap = BitmapFactory.decodeFile(file.absolutePath, opsi) ?: return null

        // 3. Putar sesuai orientasi yang dicatat kamera (EXIF)
        val derajat = try {
            when (
                ExifInterface(file.absolutePath).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            ) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        } catch (e: Exception) {
            0f
        }

        if (derajat == 0f) return bitmap

        val matrix = Matrix().apply { postRotate(derajat) }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    // Menampilkan foto bila ada, jika belum ada tampilkan huruf inisial nama
    fun tampilkan(
        context: Context,
        username: String,
        nama: String,
        imgFoto: ImageView,
        tvInisial: TextView
    ) {
        val bitmap = muatBitmap(fileFoto(context, username))

        if (bitmap != null) {
            imgFoto.setImageBitmap(bitmap)
            imgFoto.visibility = View.VISIBLE
            tvInisial.visibility = View.GONE
        } else {
            tvInisial.text = nama.trim().firstOrNull()?.uppercase() ?: "?"
            tvInisial.visibility = View.VISIBLE
            imgFoto.visibility = View.GONE
        }
    }
}