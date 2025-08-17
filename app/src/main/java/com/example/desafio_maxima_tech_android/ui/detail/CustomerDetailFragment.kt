package com.example.desafio_maxima_tech_android.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.desafio_maxima_tech_android.domain.model.Cliente
import com.example.desafio_maxima_tech_android.domain.model.Pedido
import com.example.desafio_maxima_tech_android.domain.repository.ClientesRepository
import com.example.desafio_maxima_tech_android.domain.repository.PedidosRepository
import com.example.desafio_maxima_tech_android.domain.repository.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CustomerDetailState(
    val isLoading: Boolean = true,
    val cliente: Cliente? = null,
    val pedidos: List<Pedido> = emptyList(),
    val error: String? = null,
    val isOffline: Boolean = false
)

class CustomerDetailViewModel(
    private val clientesRepository: ClientesRepository,
    private val pedidosRepository: PedidosRepository,
    private val customerId: Long
) : ViewModel() {

    private val _state = MutableStateFlow(CustomerDetailState())
    val state: StateFlow<CustomerDetailState> = _state.asStateFlow()

    init {
        observe()

        viewModelScope.launch {
            runCatching {
                clientesRepository.refreshClientes()
                pedidosRepository.refreshPedidosDoCliente(customerId)
            }
        }
    }

    private fun observe() {

        viewModelScope.launch {
            clientesRepository.observeCliente(customerId).collect { res ->
                when (res) {
                    is Resource.Loading -> _state.update { it.copy(isLoading = true, error = null) }
                    is Resource.Success -> _state.update {
                        it.copy(isLoading = false, cliente = res.data, error = null)
                    }
                    is Resource.Error -> _state.update {
                        it.copy(
                            isLoading = false,
                            cliente = res.data,
                            error = res.throwable.message,
                            isOffline = res.data != null
                        )
                    }
                }
            }
        }
       
        viewModelScope.launch {
            pedidosRepository.observePedidosDoCliente(customerId).collect { res ->
                when (res) {
                    is Resource.Loading -> _state.update { it.copy(isLoading = true, error = null) }
                    is Resource.Success -> _state.update {
                        it.copy(isLoading = false, pedidos = res.data, error = null)
                    }
                    is Resource.Error -> _state.update {
                        it.copy(
                            isLoading = false,
                            pedidos = res.data ?: emptyList(),
                            error = res.throwable.message,
                            isOffline = it.isOffline || res.data != null
                        )
                    }
                }
            }
        }
    }

    fun onPullToRefresh() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            runCatching {
                clientesRepository.refreshClientes()
                pedidosRepository.refreshPedidosDoCliente(customerId)
            }.onFailure { e ->
                _state.update { s -> s.copy(error = e.message, isLoading = false) }
            }
        }
    }
}
