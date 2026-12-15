package com.example.redoexmancompose.data

import com.example.redoexmancompose.domain.model.Libro
import com.example.redoexmancompose.domain.model.Persona

object BibliotecaData {
    private var nextPersonaId = 5L
    private var nextLibroId = 9L

    private val personas = mutableListOf(
        Persona(
            id = 1L,
            nombre = "Lucía",
            libros = mutableListOf(
                Libro(1L, "El nombre del viento", "Patrick Rothfuss", true, "Fantasía"),
                Libro(2L, "Dune", "Frank Herbert", false, "Ciencia ficción"),
                Libro(3L, "Fundación", "Isaac Asimov", true, "Aventura"),
                Libro(4L, "El Hobbit", "J.R.R. Tolkien", false, "Fantasía"),
                Libro(5L, "Neuromante", "William Gibson", true, "Aventura")
            )
        ),
        Persona(
            id = 2L,
            nombre = "Marcos",
            libros = mutableListOf(
                Libro(6L, "1984", "George Orwell", true, "Ciencia ficción"),
                Libro(7L, "La isla del tesoro", "Robert Louis Stevenson", false, "Aventura")
            )
        ),
        Persona(
            id = 3L,
            nombre = "Sofía",
            libros = mutableListOf(
                Libro(8L, "Mistborn", "Brandon Sanderson", true, "Fantasía")
            )
        ),
        Persona(
            id = 4L,
            nombre = "Daniel",
            libros = emptyList()
        )
    )

    fun getPersonas(): List<Persona> = personas.map { p -> p.copy(libros = p.libros.toList()) }

    fun addPersona(persona: Persona) {
        val nuevaPersona = persona.copy(
            id = if (persona.id == 0L) nextPersonaId++ else persona.id,
            libros = persona.libros.toList()
        )
        if (persona.id >= nextPersonaId) {
            nextPersonaId = persona.id + 1
        }
        personas.add(nuevaPersona)
    }

    fun deletePersona(personaId: Long): Result<Unit> {
        val persona = personas.find { it.id == personaId }
            ?: return Result.failure(IllegalArgumentException("No existe la persona"))

        if (persona.libros.isNotEmpty()) {
            return Result.failure(IllegalStateException("No se puede borrar una persona que tiene libros"))
        }

        personas.removeAll { it.id == personaId }
        return Result.success(Unit)
    }

    fun addOrUpdateLibro(personaId: Long, libro: Libro) {
        val indexPersona = personas.indexOfFirst { it.id == personaId }
        if (indexPersona == -1) return

        val personaActual = personas[indexPersona]
        val librosMutables = personaActual.libros.toMutableList()
        val indexLibro = librosMutables.indexOfFirst { it.id == libro.id }

        if (indexLibro != -1) {
            librosMutables[indexLibro] = libro
        } else {
            val idAsignado = if (libro.id == 0L) nextLibroId++ else libro.id
            if (libro.id >= nextLibroId) {
                nextLibroId = libro.id + 1
            }
            librosMutables.add(libro.copy(id = idAsignado))
        }

        personas[indexPersona] = personaActual.copy(libros = librosMutables)
    }

    fun deleteLibro(personaId: Long, libroId: Long) {
        val indexPersona = personas.indexOfFirst { it.id == personaId }
        if (indexPersona == -1) return

        val personaActual = personas[indexPersona]
        val librosFiltrados = personaActual.libros.filterNot { it.id == libroId }
        personas[indexPersona] = personaActual.copy(libros = librosFiltrados)
    }
}