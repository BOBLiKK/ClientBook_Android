package com.example.clientbook.repository

import com.example.clientbook.model.Category
import com.example.clientbook.model.Client
import com.example.clientbook.storage.ClientStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

object ClientRepository {

    private lateinit var storage: ClientStorage

    private val _clients = MutableStateFlow<List<Client>>(emptyList())
    private val _categories = MutableStateFlow<List<Category>>(emptyList())

    val clients: StateFlow<List<Client>> = _clients.asStateFlow()
    val categories: StateFlow<List<Category>> = _categories.asStateFlow()

    fun init(clientStorage: ClientStorage) {
        storage = clientStorage
        _categories.value = storage.loadCategories()
        _clients.value = storage.loadClients()
    }

    fun getClientById(id: Int): Client? {
        return _clients.value.find { it.id == id }
    }

    fun getCategoryById(id: Int): Category? {
        return _categories.value.find { it.id == id }
    }

    fun addClient(client: Client) {
        _clients.update { currentClients -> currentClients + client }
        storage.saveClients(_clients.value)
    }

    fun updateClient(updatedClient: Client) {
        _clients.update { currentClients ->
            currentClients.map { client ->
                if (client.id == updatedClient.id) updatedClient else client
            }
        }
        storage.saveClients(_clients.value)
    }

    fun deleteClient(clientId: Int) {
        _clients.update { currentClients ->
            currentClients.filter { client -> client.id != clientId }
        }
        storage.saveClients(_clients.value)
    }

    fun nextClientId(): Int {
        return (_clients.value.maxOfOrNull { it.id } ?: 0) + 1
    }

    fun updateCategories(updatedCategories: List<Category>) {
        _categories.value = updatedCategories
        storage.saveCategories(updatedCategories)
    }
}
