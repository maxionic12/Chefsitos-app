package com.example.pantallasconscanfoll.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.pantallasconscanfoll.RecetarioApplication
import com.example.pantallasconscanfoll.data.Receta
import com.example.pantallasconscanfoll.data.RecetaDao
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RecetarioViewModel(private val recetaDao: RecetaDao) : ViewModel() {

    val listaRecetas: StateFlow<List<Receta>> = recetaDao.obtenerTodas()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun agregarReceta(nombre: String, tiempo: String, ingredientes: String, procedimiento: String) {
        viewModelScope.launch {
            val nuevaReceta = Receta(
                nombre = nombre,
                tiempoPreparacion = tiempo,
                ingredientes = ingredientes,
                procedimiento = procedimiento
            )
            recetaDao.insertar(nuevaReceta)
        }
    }

    fun eliminarReceta(receta: Receta) {
        viewModelScope.launch {
            recetaDao.eliminar(receta)
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as RecetarioApplication)
                RecetarioViewModel(application.database.recetaDao())
            }
        }
    }
}