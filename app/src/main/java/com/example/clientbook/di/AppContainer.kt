package com.example.clientbook.di

import android.content.Context
import com.example.clientbook.domain.ClientBookInteractor
import com.example.clientbook.repository.ClientRepository
import com.example.clientbook.storage.SharedPreferencesClientStorage
import com.example.clientbook.viewmodel.CategoryViewModel
import com.example.clientbook.viewmodel.ClientFormViewModel
import com.example.clientbook.viewmodel.ClientListViewModel

class AppContainer(context: Context) {

    private val storage = SharedPreferencesClientStorage(context)

    init {
        ClientRepository.init(storage)
    }

    private val clientBookInteractor = ClientBookInteractor(ClientRepository)

    val clientListViewModelFactory: ClientListViewModel.Factory =
        ClientListViewModel.Factory(clientBookInteractor)

    val categoryViewModelFactory: CategoryViewModel.Factory =
        CategoryViewModel.Factory(clientBookInteractor)

    fun clientFormViewModelFactory(clientId: Int): ClientFormViewModel.Factory {
        return ClientFormViewModel.Factory(
            clientId = clientId,
            interactor = clientBookInteractor
        )
    }
}
