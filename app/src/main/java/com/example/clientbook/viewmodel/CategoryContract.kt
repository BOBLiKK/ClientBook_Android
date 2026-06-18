package com.example.clientbook.viewmodel

import com.example.clientbook.model.Category

object CategoryContract {

    sealed interface Intent {
        data object LoadCategories : Intent
        data class SaveCategoriesClicked(val categories: List<Category>) : Intent
    }

    data class State(
        val categories: List<Category> = emptyList(),
        val isLoading: Boolean = false,
        val toolbarTitle: String = "Categories"
    )

    sealed interface Effect {
        data class ShowMessage(val message: String) : Effect
    }
}
