package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.DebtRepository
import com.example.data.DrinkDebt
import com.example.data.PersonNote
import com.example.data.PersonWithDebts
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DebtViewModel(private val repository: DebtRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    val personsState: StateFlow<List<PersonWithDebts>> = repository.allPersonsWithDebts
        .combine(_searchQuery) { list, query ->
            if (query.isBlank()) {
                list
            } else {
                list.filter {
                    it.person.name.contains(query, ignoreCase = true) ||
                    it.person.contact.contains(query, ignoreCase = true) ||
                    it.person.noteContent.contains(query, ignoreCase = true)
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun savePerson(person: PersonNote, debts: List<DrinkDebt>) {
        viewModelScope.launch {
            repository.savePersonWithDebts(person, debts)
        }
    }

    fun deletePerson(person: PersonNote) {
        viewModelScope.launch {
            repository.deletePerson(person)
        }
    }
}

class DebtViewModelFactory(private val repository: DebtRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DebtViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DebtViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
