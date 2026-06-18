package com.example.clientbook.viewmodel

import com.example.clientbook.model.Category
import com.example.clientbook.model.Client
import com.example.clientbook.viewmodel.ClientListContract.State

object ClientListReducer {

    fun loading(previous: State): State {
        return previous.copy(isLoading = true)
    }

    fun clientsLoaded(
        previous: State,
        clients: List<Client>,
        categories: List<Category>
    ): State {
        return previous.copy(
            clients = clients,
            categories = categories,
            isLoading = false,
            isEmpty = clients.isEmpty()
        )
    }
}
