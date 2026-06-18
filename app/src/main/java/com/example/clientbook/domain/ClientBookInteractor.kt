package com.example.clientbook.domain

import com.example.clientbook.model.Category
import com.example.clientbook.model.Client
import com.example.clientbook.model.ClientType
import com.example.clientbook.repository.ClientRepository

class ClientBookInteractor(
    private val repository: ClientRepository
) {

    fun loadClients(): List<Client> = repository.clients.value

    fun loadCategories(): List<Category> = repository.categories.value

    fun getClientById(clientId: Int): Client? = repository.getClientById(clientId)

    fun deleteClient(clientId: Int) {
        repository.deleteClient(clientId)
    }

    fun saveClient(
        clientId: Int?,
        name: String,
        email: String,
        phone: String,
        type: ClientType,
        categoryId: Int,
        notes: String
    ): Client {
        val existingClient = clientId?.let(repository::getClientById)

        val client = if (existingClient == null) {
            Client(
                id = repository.nextClientId(),
                name = name,
                email = email,
                phone = phone,
                type = type,
                categoryId = categoryId,
                notes = notes
            )
        } else {
            existingClient.copy(
                name = name,
                email = email,
                phone = phone,
                categoryId = categoryId,
                notes = notes
            )
        }

        if (existingClient == null) {
            repository.addClient(client)
        } else {
            repository.updateClient(client)
        }

        return client
    }

    fun updateCategories(categories: List<Category>): List<Category> {
        val cleanedCategories = categories.map { category ->
            category.copy(
                title = category.title.trim().ifBlank { "CATEGORY ${category.id}" },
                cashback = category.cashback.trim().ifBlank { "0%" }
            )
        }
        repository.updateCategories(cleanedCategories)
        return cleanedCategories
    }
}
