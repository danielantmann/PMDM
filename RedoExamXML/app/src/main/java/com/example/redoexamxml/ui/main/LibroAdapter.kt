package com.example.redoexamxml.ui.main

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.redoexamxml.databinding.ItemLibroBinding
import com.example.redoexamxml.domain.model.Libro

class LibroAdapter(
    private val onSelectClick: (Long) -> Unit,
    private val onToggleLeidoClick: (Libro) -> Unit,
    private val onDeleteClick: (Long) -> Unit
) : ListAdapter<Libro, LibroAdapter.LibroViewHolder>(LibroDiffCallback()) {

    var idSeleccionada: Long? = null
        set(value) {
            field = value
            notifyDataSetChanged()
        }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LibroViewHolder {
        val binding = ItemLibroBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return LibroViewHolder(binding, onSelectClick, onToggleLeidoClick, onDeleteClick)
    }

    override fun onBindViewHolder(holder: LibroViewHolder, position: Int) {
        val libro = getItem(position)
        holder.bind(libro, libro.id == idSeleccionada)
    }

    class LibroViewHolder(
        private val binding: ItemLibroBinding,
        private val onSelectClick: (Long) -> Unit,
        private val onToggleLeidoClick: (Libro) -> Unit,
        private val onDeleteClick: (Long) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(libro: Libro, isSelected: Boolean) {
            with(binding) {
                tvTituloLibro.text = libro.titulo
                tvAutorLibro.text = libro.autor

                // Pill de estado de lectura
                if (libro.isLeido) {
                    tvPillLeido.text = "✓ Leído"
                    tvPillLeido.setBackgroundColor(Color.parseColor("#D1C4E9"))
                } else {
                    tvPillLeido.text = "No leído"
                    tvPillLeido.setBackgroundColor(Color.parseColor("#EEEEEE"))
                }

                // Pill de género
                tvPillGenero.text = libro.genero

                // Fondo de la tarjeta según selección
                cardLibroRoot.setCardBackgroundColor(
                    if (isSelected) Color.parseColor("#E0F7FA")
                    else Color.WHITE
                )

                // Visibilidad de acciones solo cuando está seleccionado
                val visibilidadAcciones = if (isSelected) View.VISIBLE else View.GONE
                btnToggleLeido.visibility = visibilidadAcciones
                btnBorrarLibro.visibility = visibilidadAcciones

                // Icono del botón de leído según si está leído o no
                btnToggleLeido.setImageResource(
                    if (libro.isLeido) android.R.drawable.checkbox_on_background
                    else android.R.drawable.checkbox_off_background
                )

                cardLibroRoot.setOnClickListener {
                    onSelectClick(libro.id)
                }

                btnToggleLeido.setOnClickListener {
                    onToggleLeidoClick(libro)
                }

                btnBorrarLibro.setOnClickListener {
                    onDeleteClick(libro.id)
                }
            }
        }
    }
}

class LibroDiffCallback : DiffUtil.ItemCallback<Libro>() {
    override fun areItemsTheSame(oldItem: Libro, newItem: Libro): Boolean = oldItem.id == newItem.id
    override fun areContentsTheSame(oldItem: Libro, newItem: Libro): Boolean = oldItem == newItem
}