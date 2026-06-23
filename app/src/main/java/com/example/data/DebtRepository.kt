package com.example.data

import kotlinx.coroutines.flow.Flow

class DebtRepository(private val debtDao: DebtDao) {
    val allPersonsWithDebts: Flow<List<PersonWithDebts>> = debtDao.getAllPersonsWithDebts()

    fun getPersonWithDebtsById(id: Int): Flow<PersonWithDebts?> {
        return debtDao.getPersonWithDebtsById(id)
    }

    suspend fun savePersonWithDebts(person: PersonNote, debts: List<DrinkDebt>) {
        debtDao.savePersonWithDebts(person, debts)
    }

    suspend fun deletePerson(person: PersonNote) {
        debtDao.deletePerson(person)
    }
}
