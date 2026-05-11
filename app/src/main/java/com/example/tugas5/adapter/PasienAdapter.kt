package com.example.tugas5.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.tugas5.R
import com.example.tugas5.model.Pasien

class PasienAdapter(
    private val onEditClick: (Pasien) -> Unit,
    private val onDeleteClick: (Pasien) -> Unit
) : RecyclerView.Adapter<PasienAdapter.PasienViewHolder>() {

    private val pasiens = mutableListOf<Pasien>()

    fun setData(newPasiens: List<Pasien>) {
        pasiens.clear()
        pasiens.addAll(newPasiens)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PasienViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_pasien, parent, false)
        return PasienViewHolder(view)
    }

    override fun onBindViewHolder(holder: PasienViewHolder, position: Int) {
        holder.bind(pasiens[position])
    }

    override fun getItemCount(): Int = pasiens.size

    inner class PasienViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvNama: TextView = itemView.findViewById(R.id.tvNama)
        private val tvDetail: TextView = itemView.findViewById(R.id.tvDetail)
        private val btnEdit: Button = itemView.findViewById(R.id.btnEdit)
        private val btnDelete: Button = itemView.findViewById(R.id.btnDelete)

        fun bind(pasien: Pasien) {
            tvNama.text = pasien.nama
            tvDetail.text = "Umur: ${pasien.umur} | Alamat: ${pasien.alamat}"
            btnEdit.setOnClickListener { onEditClick(pasien) }
            btnDelete.setOnClickListener { onDeleteClick(pasien) }
        }
    }
}