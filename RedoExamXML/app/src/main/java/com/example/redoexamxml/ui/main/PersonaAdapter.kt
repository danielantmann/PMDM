package com.example.redoexamxml.ui.main

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.redoexamxml.databinding.ItemPersonaBinding
import com.example.redoexamxml.domain.model.Persona

class PersonaAdapter(
    private val onSelectClick: (Long) -> Unit
) : ListAdapter<Persona, PersonaAdapter.PersonaViewHolder>(PersonaDiffCallback()) {

    var idSeleccionada: Long? = null
        set(value) {
            field = value
            notifyDataSetChanged()
        }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PersonaViewHolder {
        val binding = ItemPersonaBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return PersonaViewHolder(binding, onSelectClick)
    }

    override fun onBindViewHolder(holder: PersonaViewHolder, position: Int) {
        val persona = getItem(position)
        holder.bind(persona, persona.id == idSeleccionada)
    }

    class PersonaViewHolder(
        private val binding: ItemPersonaBinding,
        private val onSelectClick: (Long) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(persona: Persona, isSelected: Boolean) {
            with(binding) {
                val iniciales = persona.nombre.trim()
                    .split(" ")
                    .filter { it.isNotBlank() }
                    .take(2)
                    .joinToString("") { it.first().uppercase() }
                    .ifEmpty { "?" }

                tvInicialesPersona.text = iniciales
                tvNombrePersona.text = persona.nombre
                tvNumLibrosPersona.text = "${persona.libros.size} libros"

                cardPersonaRoot.setCardBackgroundColor(
                    if (isSelected) Color.parseColor("#E0F7FA")
                    else Color.WHITE
                )

                cardPersonaRoot.setOnClickListener {
                    onSelectClick(persona.id)
                }
            }
        }
    }
}

class PersonaDiffCallback : DiffUtil.ItemCallback<Persona>() {
    override fun areItemsTheSame(oldItem: Persona, newItem: Persona): Boolean = oldItem.id == newItem.id
    override fun areContentsTheSame(oldItem: Persona, newItem: Persona): Boolean = oldItem == newItem
}