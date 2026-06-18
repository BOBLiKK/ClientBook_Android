package com.example.clientbook.viewmodel

import com.example.clientbook.model.Category
import com.example.clientbook.model.Client
import com.example.clientbook.model.ClientType
import com.example.clientbook.viewmodel.ClientFormContract.State

object ClientFormReducer {

    fun loading(previous: State): State {
        return previous.copy(isLoading = true)
    }

    fun formLoaded(
        previous: State,
        client: Client?,
        categories: List<Category>
    ): State {
        val isEditMode = client != null
        val selectedCategoryId = client?.categoryId ?: categories.firstOrNull()?.id

        return previous.copy(
            clientId = client?.id,
            name = client?.name.orEmpty(),
            email = client?.email.orEmpty(),
            phone = client?.phone.orEmpty(),
            type = client?.type ?: ClientType.INDIVIDUAL,
            categoryId = selectedCategoryId,
            notes = client?.notes.orEmpty(),
            categories = categories,
            isEditMode = isEditMode,
            isClientTypeEnabled = !isEditMode,
            isDeleteVisible = isEditMode,
            toolbarTitle = if (isEditMode) "Edit Client" else "Add Client",
            isLoading = false
        )
    }
}
