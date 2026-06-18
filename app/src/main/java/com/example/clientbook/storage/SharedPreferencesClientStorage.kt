package com.example.clientbook.storage

import android.content.Context
import com.example.clientbook.model.Category
import com.example.clientbook.model.Client
import com.example.clientbook.model.ClientType
import org.json.JSONArray
import org.json.JSONObject

class SharedPreferencesClientStorage(context: Context) : ClientStorage {

    private val preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    override fun loadClients(): List<Client> {
        ensureInitialDataExists()
        val rawJson = preferences.getString(KEY_CLIENTS, null) ?: return emptyList()
        return parseClients(rawJson)
    }

    override fun saveClients(clients: List<Client>) {
        preferences.edit()
            .putString(KEY_CLIENTS, clientsToJson(clients).toString())
            .putBoolean(KEY_INITIALIZED, true)
            .apply()
    }

    override fun loadCategories(): List<Category> {
        ensureInitialDataExists()
        val rawJson = preferences.getString(KEY_CATEGORIES, null) ?: return emptyList()
        return parseCategories(rawJson)
    }

    override fun saveCategories(categories: List<Category>) {
        preferences.edit()
            .putString(KEY_CATEGORIES, categoriesToJson(categories).toString())
            .putBoolean(KEY_INITIALIZED, true)
            .apply()
    }

    private fun ensureInitialDataExists() {
        if (preferences.getBoolean(KEY_INITIALIZED, false)) return

        preferences.edit()
            .putString(KEY_CLIENTS, clientsToJson(defaultClients()).toString())
            .putString(KEY_CATEGORIES, categoriesToJson(defaultCategories()).toString())
            .putBoolean(KEY_INITIALIZED, true)
            .apply()
    }

    private fun parseClients(rawJson: String): List<Client> {
        return try {
            val array = JSONArray(rawJson)
            buildList {
                for (index in 0 until array.length()) {
                    val item = array.getJSONObject(index)
                    add(
                        Client(
                            id = item.getInt("id"),
                            name = item.getString("name"),
                            email = item.optString("email"),
                            phone = item.optString("phone"),
                            type = ClientType.valueOf(item.optString("type", ClientType.INDIVIDUAL.name)),
                            categoryId = item.optInt("categoryId", 1),
                            notes = item.optString("notes")
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun parseCategories(rawJson: String): List<Category> {
        return try {
            val array = JSONArray(rawJson)
            buildList {
                for (index in 0 until array.length()) {
                    val item = array.getJSONObject(index)
                    add(
                        Category(
                            id = item.getInt("id"),
                            title = item.getString("title"),
                            cashback = item.optString("cashback")
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun clientsToJson(clients: List<Client>): JSONArray {
        val array = JSONArray()
        clients.forEach { client ->
            array.put(
                JSONObject()
                    .put("id", client.id)
                    .put("name", client.name)
                    .put("email", client.email)
                    .put("phone", client.phone)
                    .put("type", client.type.name)
                    .put("categoryId", client.categoryId)
                    .put("notes", client.notes)
            )
        }
        return array
    }

    private fun categoriesToJson(categories: List<Category>): JSONArray {
        val array = JSONArray()
        categories.forEach { category ->
            array.put(
                JSONObject()
                    .put("id", category.id)
                    .put("title", category.title)
                    .put("cashback", category.cashback)
            )
        }
        return array
    }

    private fun defaultClients(): List<Client> {
        return listOf(
            Client(
                id = 1,
                name = "John Doe",
                email = "john@example.com",
                phone = "+370 600 10001",
                type = ClientType.INDIVIDUAL,
                categoryId = 1,
                notes = "Regular private client"
            ),
            Client(
                id = 2,
                name = "Baltic Trade UAB",
                email = "office@baltictrade.lt",
                phone = "+370 600 20002",
                type = ClientType.COMPANY,
                categoryId = 2,
                notes = "Business client with premium cashback"
            )
        )
    }

    private fun defaultCategories(): List<Category> {
        return listOf(
            Category(1, "REGULAR", "1%"),
            Category(2, "PREMIUM", "5%"),
            Category(3, "VIP", "10%")
        )
    }

    companion object {
        private const val PREF_NAME = "client_book_storage"
        private const val KEY_INITIALIZED = "initialized"
        private const val KEY_CLIENTS = "clients"
        private const val KEY_CATEGORIES = "categories"
    }
}
