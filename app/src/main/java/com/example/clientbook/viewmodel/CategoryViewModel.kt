package com.example.clientbook.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.clientbook.domain.ClientBookInteractor
import com.example.clientbook.viewmodel.CategoryContract.Effect
import com.example.clientbook.viewmodel.CategoryContract.Intent
import com.example.clientbook.viewmodel.CategoryContract.State
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class CategoryViewModel(
    private val interactor: ClientBookInteractor
) : ViewModel() {

    private val intents = Channel<Intent>(Channel.UNLIMITED)

    private val _state = MutableStateFlow(State())
    val state: StateFlow<State> = _state.asStateFlow()

    private val _effect = MutableSharedFlow<Effect>()
    val effect: SharedFlow<Effect> = _effect.asSharedFlow()

    init {
        viewModelScope.launch {
            intents.receiveAsFlow().collect(::handleIntent)
        }

        accept(Intent.LoadCategories)
    }

    fun accept(intent: Intent) {
        viewModelScope.launch {
            intents.send(intent)
        }
    }

    private suspend fun handleIntent(intent: Intent) {
        when (intent) {
            Intent.LoadCategories -> loadCategories()
            is Intent.SaveCategoriesClicked -> saveCategories(intent)
        }
    }

    private fun loadCategories() {
        _state.value = CategoryReducer.loading(_state.value)
        _state.value = CategoryReducer.categoriesLoaded(
            previous = _state.value,
            categories = interactor.loadCategories()
        )
    }

    private suspend fun saveCategories(intent: Intent.SaveCategoriesClicked) {
        val updatedCategories = interactor.updateCategories(intent.categories)
        _state.value = CategoryReducer.categoriesLoaded(_state.value, updatedCategories)
        _effect.emit(Effect.ShowMessage("Categories saved"))
    }

    class Factory(
        private val interactor: ClientBookInteractor
    ) : ViewModelProvider.Factory {

        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(CategoryViewModel::class.java)) {
                return CategoryViewModel(interactor) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
