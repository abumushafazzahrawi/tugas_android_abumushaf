package com.example.eatik

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.graphics.Color
import android.text.Layout
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.view.menu.ListMenuItemView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.eatik.databinding.DeletemenudialogBinding
import com.example.eatik.databinding.ItemMenuBinding
import com.example.eatik.menu.Menu

class MenuAdapter (
    private var listMenu: List<Menu>,
    private val onDeleteClick: (Int) -> Unit
) : RecyclerView.Adapter<MenuAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemMenuBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val binding = ItemMenuBinding.inflate(LayoutInflater.from(parent.context), parent, false)

        return ViewHolder(binding)
    }


    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val menu = listMenu[position]
        holder.binding.tvId.text = "ID ${menu.id}"
        holder.binding.tvNama.text = menu.nama
        holder.binding.tvHarga.text = "Rp ${menu.harga}"
        holder.binding.tvDeskripsi.text = menu.deskripsi
        holder.binding.tvKategori.text = menu.kategori
        holder.binding.tvStatus.text = menu.status

        val baseurl = "http://192.168.0.32:8080/uploads/"

        Glide.with(holder.itemView.context)
            .load(baseurl + menu.foto)
            .placeholder(R.drawable.ic_progress)
            .error(R.drawable.ic_launcher_background)
            .into(holder.binding.ivMenuImage)

        if (menu.status == "HABIS") {
            holder.binding.tvStatus.setTextColor(Color.RED)
        } else {
            holder.binding.tvStatus.setTextColor(Color.GREEN)
        }

        holder.binding.ivDelete.setOnClickListener {
            val binding = DeletemenudialogBinding.inflate(
                LayoutInflater.from(holder.itemView.context)
            )

            val dialog = AlertDialog.Builder(holder.itemView.context)
                .setView(binding.root)
                .create()

            binding.tvMessage.text = "Apakah kamu ingin menghapus ${menu.nama}?"

            binding.btnBatal.setOnClickListener {
                dialog.dismiss()
            }

            binding.btnHapus.setOnClickListener {
                onDeleteClick(menu.id)
                dialog.dismiss()
            }

            dialog.show()
            }
        }

    override fun getItemCount(): Int = listMenu.size

    @SuppressLint("NotifyDataSetChanged")
    fun updateData(newlist: List<Menu>) {
        listMenu = newlist
        notifyDataSetChanged()

    }
}