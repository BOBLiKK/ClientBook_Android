package com.example.clientbook.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.clientbook.domain.ClientBookInteractor
import com.example.clientbook.viewmodel.ClientFormContract.Effect
import com.example.clientbook.viewmodel.ClientFormContract.Intent
import com.example.clientbook.viewmodel.ClientFormContract.State
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class ClientFormViewModel(
    private val clientId: Int,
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

        accept(Intent.LoadForm)
    }

    fun accept(intent: Intent) {
        viewModelScope.launch {
            intents.send(intent)
        }
    }

    private suspend fun handleIntent(intent: Intent) {
        when (intent) {
            Intent.LoadForm -> loadForm()
            Intent.BackClicked,
            Intent.CancelClicked -> _effect.emit(Effect.CloseScreen)
            Intent.DeleteClicked -> deleteClient()
            is Intent.SaveClicked -> saveClient(intent)
        }
    }

    private fun loadForm() {
        _state.value = ClientFormReducer.loading(_state.value)
        val client = if (clientId == NEW_CLIENT_ID) null else interactor.getClientById(clientId)
        _state.value = ClientFormReducer.formLoaded(
            previous = _state.value,
            client = client,
            categories = interactor.loadCategories()
        )
    }

    private suspend fun saveClient(intent: Intent.SaveClicked) {
        val name = intent.name.trim()
        val email = intent.email.trim()
        val phone = intent.phone.trim()
        val notes = intent.notes.trim()
        val categoryId = intent.categoryId

        if (name.isBlank()) {
            _effect.emit(Effect.ShowNameError("Name is required"))
            return
        }

        if (categoryId == null) {
            _effect.emit(Effect.ShowMessage("Select category"))
            return
        }

        val savedClient = interactor.saveClient(
            clientId = _state.value.clientId,
            name = name,
            email = email,
            phone = phone,
            type = intent.type,
            categoryId = categoryId,
            notes = notes
        )

        _state.value = _state.value.copy(
            clientId = savedClient.id,
            name = savedClient.name,
            email = savedClient.email,
            phone = savedClient.phone,
            type = savedClient.type,
            categoryId = savedClient.categoryId,
            notes = savedClient.notes,
            isEditMode = true,
            isClientTypeEnabled = false,
            isDeleteVisible = true,
            toolbarTitle = "Edit Client"
        )

        _effect.emit(Effect.ShowMessage("Client saved"))
        _effect.emit(Effect.CloseScreen)
    }

    private suspend fun deleteClient() {
        val id = _state.value.clientId ?: return
        interactor.deleteClient(id)
        _effect.emit(Effect.ShowMessage("Client deleted"))
        _effect.emit(Effect.CloseScreen)
    }

    class Factory(
        private val clientId: Int,
        private val interactor: ClientBookInteractor
    ) : ViewModelProvider.Factory {

        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ClientFormViewModel::class.java)) {
                return ClientFormViewModel(clientId, interactor) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }

    companion object {
        const val NEW_CLIENT_ID = -1
    }
}
