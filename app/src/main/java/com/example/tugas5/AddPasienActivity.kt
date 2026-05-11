package com.example.tugas5

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.tugas5.model.Pasien
import com.example.tugas5.network.RetrofitClient
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

class AddPasienActivity : AppCompatActivity() {

    private lateinit var etNama: TextInputEditText
    private lateinit var etUmur: TextInputEditText
    private lateinit var etAlamat: TextInputEditText
    private lateinit var btnSave: Button
    private lateinit var progressBar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_pasien)

        etNama = findViewById(R.id.etNama)
        etUmur = findViewById(R.id.etUmur)
        etAlamat = findViewById(R.id.etAlamat)
        btnSave = findViewById(R.id.btnSave)
        progressBar = findViewById(R.id.progressBar)

        btnSave.setOnClickListener { savePasien() }
    }

    private fun getToken(): String {
        val prefs = getSharedPreferences("auth", MODE_PRIVATE)
        val token = prefs.getString("token", "") ?: ""
        return "Bearer $token"
    }

    private fun savePasien() {
        val nama = etNama.text.toString().trim()
        val umurStr = etUmur.text.toString().trim()
        val alamat = etAlamat.text.toString().trim()

        if (nama.isEmpty() || umurStr.isEmpty() || alamat.isEmpty()) {
            Toast.makeText(this, "Lengkapi data", Toast.LENGTH_SHORT).show()
            return
        }

        val pasien = Pasien(null, nama, umurStr.toIntOrNull() ?: 0, alamat)

        lifecycleScope.launch {
            progressBar.visibility = View.VISIBLE
            try {
                val response = RetrofitClient.apiService.createPasien(getToken(), pasien)
                if (response.isSuccessful) {
                    Toast.makeText(this@AddPasienActivity, "Berhasil!", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    val errorJson = response.errorBody()?.string()
                    Toast.makeText(this@AddPasienActivity, "Validasi Gagal: $errorJson", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@AddPasienActivity, "Koneksi Bermasalah", Toast.LENGTH_SHORT).show()
            } finally {
                progressBar.visibility = View.GONE
            }
        }
    }
}