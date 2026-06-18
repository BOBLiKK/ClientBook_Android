package com.example.clientbook.viewmodel

import com.example.clientbook.model.Category
import com.example.clientbook.model.Client

object ClientListContract {

    sealed interface Intent {
        data object LoadClients : Intent
        data object AddClientClicked : Intent
        data class EditClientClicked(val clientId: Int) : Intent
        data class DeleteClientClicked(val clientId: Int) : Intent
    }

    data class State(
        val clients: List<Client> = emptyList(),
        val categories: List<Category> = emptyList(),
        val isLoading: Boolean = false,
        val isEmpty: Boolean = true,
        val toolbarTitle: String = "Clients"
    )

    sealed interface Effect {
        data object OpenAddClientScreen : Effect
        data class OpenEditClientScreen(val clientId: Int) : Effect
        data class ShowMessage(val message: String) : Effect
    }
}
