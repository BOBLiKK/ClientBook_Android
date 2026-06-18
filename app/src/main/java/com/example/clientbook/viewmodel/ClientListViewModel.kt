package com.example.clientbook.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.clientbook.domain.ClientBookInteractor
import com.example.clientbook.viewmodel.ClientListContract.Effect
import com.example.clientbook.viewmodel.ClientListContract.Intent
import com.example.clientbook.viewmodel.ClientListContract.State
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class ClientListViewModel(
    private val interactor: ClientBookInteractor
) : ViewModel() {

    private val intents = Channel<Intent>(Channel.UNLIMITED)

    private val _state = MutableStateFlow(State())
    val state: StateFlow<State> = _state.asStateFlow()

    private val _effect = MutableSharedFlow<Effect>()
    val effect: SharedFlow<Effect> = _effect.asSharedFlow()

    init {
        viewModelScope.launch {
            intents.receiveAsFlow().collect(::handleIntent)
        }

        accept(Intent.LoadClients)
    }

    fun accept(intent: Intent) {
        viewModelScope.launch {
            intents.send(intent)
        }
    }

    private suspend fun handleIntent(intent: Intent) {
        when (intent) {
            Intent.LoadClients -> loadClients()
            Intent.AddClientClicked -> _effect.emit(Effect.OpenAddClientScreen)
            is Intent.EditClientClicked -> _effect.emit(Effect.OpenEditClientScreen(intent.clientId))
            is Intent.DeleteClientClicked -> deleteClient(intent.clientId)
        }
    }

    private fun loadClients() {
        _state.value = ClientListReducer.loading(_state.value)
        _state.value = ClientListReducer.clientsLoaded(
            previous = _state.value,
            clients = interactor.loadClients(),
            categories = interactor.loadCategories()
        )
    }

    private suspend fun deleteClient(clientId: Int) {
        interactor.deleteClient(clientId)
        loadClients()
        _effect.emit(Effect.ShowMessage("Client deleted"))
    }

    class Factory(
        private val interactor: ClientBookInteractor
    ) : ViewModelProvider.Factory {

        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ClientListViewModel::class.java)) {
                return ClientListViewModel(interactor) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
