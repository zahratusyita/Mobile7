package com.example.pem5.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.pem5.R
import com.example.pem5.model.Pasien

class PasienAdapter : RecyclerView.Adapter<PasienAdapter.PasienViewHolder>() {

    private val listPasien = mutableListOf<Pasien>()

    // Fungsi untuk mengisi / mengganti data di adapter
    fun setData(data: List<Pasien>) {
        listPasien.clear()
        listPasien.addAll(data)
        notifyDataSetChanged()
    }

    // Membuat ViewHolder baru dari layout item_pasien.xml
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PasienViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_pasien, parent, false)
        return PasienViewHolder(view)
    }

    // Mengisi data ke ViewHolder sesuai posisi
    override fun onBindViewHolder(holder: PasienViewHolder, position: Int) {
        holder.bind(listPasien[position])
    }

    override fun getItemCount(): Int = listPasien.size

    // ViewHolder: referensi ke komponen view di dalam satu item kartu
    class PasienViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvInisial: TextView = itemView.findViewById(R.id.tvInisial)
        private val tvNama: TextView = itemView.findViewById(R.id.tvNama)
        private val tvTanggalLahir: TextView = itemView.findViewById(R.id.tvTanggalLahir)
        private val tvJenisKelamin: TextView = itemView.findViewById(R.id.tvJenisKelamin)
        private val tvAlamat: TextView = itemView.findViewById(R.id.tvAlamat)
        private val tvNoTelepon: TextView = itemView.findViewById(R.id.tvNoTelepon)

        fun bind(pasien: Pasien) {
            tvNama.text = pasien.nama
            tvInisial.text = pasien.nama
                .trim()
                .firstOrNull()
                ?.uppercaseChar()
                ?.toString()
                ?: "P"
            tvTanggalLahir.text = pasien.tanggal_lahir

            val kelamin = if (pasien.jenis_kelamin == "L") "Laki-laki" else "Perempuan"
            tvJenisKelamin.text = kelamin

            tvAlamat.text = pasien.alamat
            tvNoTelepon.text = pasien.no_telepon
        }
    }
}
