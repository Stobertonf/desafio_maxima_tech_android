package com.example.desafio_maxima_tech_android.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.desafio_maxima_tech_android.domain.model.Cliente
import com.example.desafio_maxima_tech_android.domain.repository.ClientesRepository
import com.example.desafio_maxima_tech_android.domain.repository.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect

data class HomeState(
    val isLoading: Boolean = true,
    val clientes: List<Cliente> = emptyList(),
    val error: String? = null,
    val isOffline: Boolean = false
)

class HomeViewModel(
    private val clientesRepository: ClientesRepository
) : ViewModel() {

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    init {
        observeClientes()
        // opcional: forçar refresh no primeiro load
        viewModelScope.launch {
            runCatching { clientesRepository.refreshClientes() }
        }
    }

    private fun observeClientes() {
        viewModelScope.launch {
            clientesRepository.observeClientes().collect { res: Resource<List<Cliente>> ->
                when (res) {
                    is Resource.Loading -> _state.update { it.copy(isLoading = true, error = null) }
                    is Resource.Success -> _state.update {
                        it.copy(isLoading = false, clientes = res.data, error = null)
                    }
                    is Resource.Error -> _state.update {
                        it.copy(
                            isLoading = false,
                            clientes = res.data ?: emptyList(),
                            error = res.throwable.message ?: "Erro ao carregar",
                            isOffline = res.data != null // temos cache → provável offline
                        )
                    }
                }
            }
        }
    }

    fun onPullToRefresh() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            runCatching { clientesRepository.refreshClientes() }
                .onFailure { e -> _state.update { s -> s.copy(error = e.message) } }
        }
    }
}
