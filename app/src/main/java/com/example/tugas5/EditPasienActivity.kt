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

class EditPasienActivity : AppCompatActivity() {

    private lateinit var etNama: TextInputEditText
    private lateinit var etUmur: TextInputEditText
    private lateinit var etAlamat: TextInputEditText
    private lateinit var btnUpdate: Button
    private lateinit var progressBar: ProgressBar
    private var pasienId: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_pasien)

        etNama = findViewById(R.id.etNama)
        etUmur = findViewById(R.id.etUmur)
        etAlamat = findViewById(R.id.etAlamat)
        btnUpdate = findViewById(R.id.btnUpdate)
        progressBar = findViewById(R.id.progressBar)

        // Ambil data dari intent
        pasienId = intent.getIntExtra("PASIEN_ID", 0)
        etNama.setText(intent.getStringExtra("PASIEN_NAMA"))
        etUmur.setText(intent.getIntExtra("PASIEN_UMUR", 0).toString())
        etAlamat.setText(intent.getStringExtra("PASIEN_ALAMAT"))

        btnUpdate.setOnClickListener {
            val nama = etNama.text.toString().trim()
            val umurStr = etUmur.text.toString().trim()
            val alamat = etAlamat.text.toString().trim()

            if (nama.isEmpty() || umurStr.isEmpty() || alamat.isEmpty()) {
                Toast.makeText(this, "Data tidak boleh kosong", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val updateData = Pasien(
                id = pasienId,
                nama = nama,
                umur = umurStr.toIntOrNull() ?: 0,
                alamat = alamat
            )

            updatePasien(updateData)
        }
    }

    // Fungsi untuk mengambil token dari SharedPreferences
    private fun getToken(): String {
        val prefs = getSharedPreferences("auth", MODE_PRIVATE)
        val token = prefs.getString("token", "") ?: ""
        return "Bearer $token"
    }

    private fun updatePasien(pasien: Pasien) {
        lifecycleScope.launch {
            progressBar.visibility = View.VISIBLE
            try {
                // PERHATIKAN URUTAN INI: (token, id, body)
                // Pastikan di ApiService.kt urutannya juga: token, id, pasien
                val response = RetrofitClient.apiService.updatePasien(
                    getToken(),
                    pasienId,
                    pasien
                )

                if (response.isSuccessful) {
                    Toast.makeText(this@EditPasienActivity, "Update Berhasil", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@EditPasienActivity, "Gagal: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@EditPasienActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                progressBar.visibility = View.GONE
            }
        }
    }
}