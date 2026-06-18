package com.example.clientbook.viewmodel

import com.example.clientbook.model.Category
import com.example.clientbook.viewmodel.CategoryContract.State

object CategoryReducer {

    fun loading(previous: State): State {
        return previous.copy(isLoading = true)
    }

    fun categoriesLoaded(
        previous: State,
        categories: List<Category>
    ): State {
        return previous.copy(
            categories = categories,
            isLoading = false
        )
    }
}
