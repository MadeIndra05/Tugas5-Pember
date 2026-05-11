package com.example.tugas5

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.tugas5.adapter.PasienAdapter
import com.example.tugas5.model.Pasien
import com.example.tugas5.network.RetrofitClient
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var rvPasien: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var adapter: PasienAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        rvPasien = findViewById(R.id.rvVehicles)
        progressBar = findViewById(R.id.progressBar)
        val fabAdd = findViewById<FloatingActionButton>(R.id.fabAdd)
        val btnLogout = findViewById<Button>(R.id.btnLogout)

        adapter = PasienAdapter(
            onEditClick = { pasien ->
                val intent = Intent(this, EditPasienActivity::class.java).apply {
                    putExtra("PASIEN_ID", pasien.id)
                    putExtra("PASIEN_NAMA", pasien.nama)
                    putExtra("PASIEN_UMUR", pasien.umur)
                    putExtra("PASIEN_ALAMAT", pasien.alamat)
                }
                startActivity(intent)
            },
            onDeleteClick = { pasien -> showDeleteConfirmation(pasien) }
        )

        rvPasien.layoutManager = LinearLayoutManager(this)
        rvPasien.adapter = adapter

        fabAdd.setOnClickListener { startActivity(Intent(this, AddPasienActivity::class.java)) }
        btnLogout.setOnClickListener { showLogoutConfirmation() }

        loadPasien()
    }

    override fun onResume() {
        super.onResume()
        loadPasien()
    }

    private fun getToken(): String {
        val prefs = getSharedPreferences("auth", MODE_PRIVATE)
        val token = prefs.getString("token", "") ?: ""
        return "Bearer $token"
    }

    private fun loadPasien() {
        lifecycleScope.launch {
            progressBar.visibility = View.VISIBLE
            try {
                val response = RetrofitClient.apiService.getPasien(getToken())
                if (response.isSuccessful) {
                    adapter.setData(response.body()?.data ?: emptyList())
                } else {
                    Toast.makeText(this@MainActivity, "Gagal: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                progressBar.visibility = View.GONE
            }
        }
    }

    private fun showDeleteConfirmation(pasien: Pasien) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Data")
            .setMessage("Yakin hapus ${pasien.nama}?")
            .setPositiveButton("Hapus") { _, _ -> deletePasien(pasien.id!!) }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun deletePasien(id: Int) {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.deletePasien(getToken(), id)
                if (response.isSuccessful) loadPasien()
            } catch (e: Exception) { /* Log Error */ }
        }
    }

    private fun showLogoutConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("Logout")
            .setMessage("Yakin ingin keluar?")
            .setPositiveButton("Ya") { _, _ ->
                getSharedPreferences("auth", MODE_PRIVATE).edit().clear().apply()
                val intent = Intent(this, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }
            .setNegativeButton("Tidak", null)
            .show()
    }
}