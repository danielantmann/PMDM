package com.example.redoexamxml.ui.main

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.redoexamxml.R
import com.example.redoexamxml.databinding.ActivityMainBinding
import com.example.redoexamxml.di.AppModule

class MainActivity : AppCompatActivity() {

    private val binding: ActivityMainBinding by lazy { ActivityMainBinding.inflate(layoutInflater) }

    private val viewModel: MainViewModel by viewModels {
        MainViewModel.MainViewModelFactory(
            cargarPersonasUseCase = AppModule.cargarPersonasUseCase,
            addLibroUseCase = AppModule.addLibroUseCase,
            deleteLibroUseCase = AppModule.deleteLibroUseCase,
            deletePersonaUseCase = AppModule.deletePersonaUseCase
        )
    }

    private val personaAdapter: PersonaAdapter by lazy {
        PersonaAdapter(
            onSelectClick = { personaId -> viewModel.handleSelectPersona(personaId) }
        )
    }

    private val libroAdapter: LibroAdapter by lazy {
        LibroAdapter(
            onSelectClick = { libroId -> viewModel.handleSelectLibro(libroId) },
            onToggleLeidoClick = { libro -> viewModel.handleToggleLeidoLibro(libro) },
            onDeleteClick = { libroId -> viewModel.handleDeleteLibro(libroId) }
        )
    }

    private var isUpdatingFromViewModel = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupRecyclerViews()
        observarEstado()
        setupEventos()
    }

    private fun setupRecyclerViews() {
        binding.recyclerPersonas.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.recyclerPersonas.adapter = personaAdapter

        binding.recyclerLibros.layoutManager = LinearLayoutManager(this)
        binding.recyclerLibros.adapter = libroAdapter
    }

    private fun setupEventos() {
        with(binding) {
            etTitulo.addTextChangedListener {
                if (!isUpdatingFromViewModel) {
                    val form = viewModel.state.value?.nuevoLibro ?: return@addTextChangedListener
                    viewModel.handleFormChange(
                        titulo = it?.toString() ?: "",
                        autor = etAutor.text?.toString() ?: form.autor,
                        isLeido = cbLeido.isChecked,
                        genero = obtenerGeneroSeleccionado(form.genero)
                    )
                }
            }

            etAutor.addTextChangedListener {
                if (!isUpdatingFromViewModel) {
                    val form = viewModel.state.value?.nuevoLibro ?: return@addTextChangedListener
                    viewModel.handleFormChange(
                        titulo = etTitulo.text?.toString() ?: form.titulo,
                        autor = it?.toString() ?: "",
                        isLeido = cbLeido.isChecked,
                        genero = obtenerGeneroSeleccionado(form.genero)
                    )
                }
            }

            cbLeido.setOnCheckedChangeListener { _, isChecked ->
                if (!isUpdatingFromViewModel) {
                    val form = viewModel.state.value?.nuevoLibro ?: return@setOnCheckedChangeListener
                    viewModel.handleFormChange(
                        titulo = etTitulo.text?.toString() ?: form.titulo,
                        autor = etAutor.text?.toString() ?: form.autor,
                        isLeido = isChecked,
                        genero = obtenerGeneroSeleccionado(form.genero)
                    )
                }
            }

            rgGenero.setOnCheckedChangeListener { _, checkedId ->
                if (!isUpdatingFromViewModel) {
                    val form = viewModel.state.value?.nuevoLibro ?: return@setOnCheckedChangeListener
                    val genero = when (checkedId) {
                        R.id.rbFantasia -> "Fantasía"
                        R.id.rbCienciaFiccion -> "Ciencia ficción"
                        R.id.rbAventura -> "Aventura"
                        else -> form.genero
                    }
                    viewModel.handleFormChange(
                        titulo = etTitulo.text?.toString() ?: form.titulo,
                        autor = etAutor.text?.toString() ?: form.autor,
                        isLeido = cbLeido.isChecked,
                        genero = genero
                    )
                }
            }

            btnAnadirLibro.setOnClickListener {
                viewModel.handleAddLibro()
            }

            btnBorrarPersona.setOnClickListener {
                viewModel.handleDeletePersona()
            }
        }
    }

    private fun obtenerGeneroSeleccionado(fallback: String): String {
        return when (binding.rgGenero.checkedRadioButtonId) {
            R.id.rbFantasia -> "Fantasía"
            R.id.rbCienciaFiccion -> "Ciencia ficción"
            R.id.rbAventura -> "Aventura"
            else -> fallback
        }
    }

    private fun observarEstado() {
        viewModel.state.observe(this) { state ->
            personaAdapter.submitList(state.personas.toList())
            personaAdapter.idSeleccionada = state.personaSeleccionadaId

            val personaSeleccionada = state.personas.find { it.id == state.personaSeleccionadaId }
            val libros = personaSeleccionada?.libros ?: emptyList()

            binding.tvTituloLibros.text = personaSeleccionada?.let { "Libros de ${it.nombre}" } ?: "Libros"
            binding.tvContadorLibros.text = "${libros.size} libros"
            binding.tvTituloFormulario.text = personaSeleccionada?.let { "Añadir libro a ${it.nombre}" } ?: "Añadir libro"

            if (libros.isEmpty()) {
                binding.tvLibrosVacio.visibility = View.VISIBLE
                binding.recyclerLibros.visibility = View.GONE
            } else {
                binding.tvLibrosVacio.visibility = View.GONE
                binding.recyclerLibros.visibility = View.VISIBLE
            }

            libroAdapter.submitList(libros.toList())
            libroAdapter.idSeleccionada = state.libroSeleccionadoId

            isUpdatingFromViewModel = true
            val form = state.nuevoLibro
            if (binding.etTitulo.text?.toString() != form.titulo) {
                binding.etTitulo.setText(form.titulo)
            }
            if (binding.etAutor.text?.toString() != form.autor) {
                binding.etAutor.setText(form.autor)
            }
            if (binding.cbLeido.isChecked != form.isLeido) {
                binding.cbLeido.isChecked = form.isLeido
            }
            val targetRadioId = when (form.genero) {
                "Fantasía" -> R.id.rbFantasia
                "Ciencia ficción" -> R.id.rbCienciaFiccion
                "Aventura" -> R.id.rbAventura
                else -> R.id.rbFantasia
            }
            if (binding.rgGenero.checkedRadioButtonId != targetRadioId) {
                binding.rgGenero.check(targetRadioId)
            }
            isUpdatingFromViewModel = false

            state.error?.let { error ->
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show()
                viewModel.clearMessages()
            }
            state.mensaje?.let { mensaje ->
                Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
                viewModel.clearMessages()
            }
        }
    }
}