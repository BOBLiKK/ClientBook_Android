package com.example.clientbook.viewmodel

import com.example.clientbook.model.Category
import com.example.clientbook.model.ClientType

object ClientFormContract {

    sealed interface Intent {
        data object LoadForm : Intent
        data object BackClicked : Intent
        data object CancelClicked : Intent
        data object DeleteClicked : Intent
        data class SaveClicked(
            val name: String,
            val email: String,
            val phone: String,
            val type: ClientType,
            val categoryId: Int?,
            val notes: String
        ) : Intent
    }

    data class State(
        val clientId: Int? = null,
        val name: String = "",
        val email: String = "",
        val phone: String = "",
        val type: ClientType = ClientType.INDIVIDUAL,
        val categoryId: Int? = null,
        val notes: String = "",
        val categories: List<Category> = emptyList(),
        val isEditMode: Boolean = false,
        val isClientTypeEnabled: Boolean = true,
        val isDeleteVisible: Boolean = false,
        val toolbarTitle: String = "Add Client",
        val isLoading: Boolean = false
    )

    sealed interface Effect {
        data object CloseScreen : Effect
        data class ShowMessage(val message: String) : Effect
        data class ShowNameError(val message: String) : Effect
    }
}
