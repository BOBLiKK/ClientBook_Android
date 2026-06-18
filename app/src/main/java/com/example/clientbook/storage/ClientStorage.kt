package com.example.clientbook.storage

import com.example.clientbook.model.Category
import com.example.clientbook.model.Client

interface ClientStorage {
    fun loadClients(): List<Client>
    fun saveClients(clients: List<Client>)
    fun loadCategories(): List<Category>
    fun saveCategories(categories: List<Category>)
}
