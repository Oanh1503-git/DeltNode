package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface DebtDao {
    @Transaction
    @Query("SELECT * FROM persons ORDER BY createdAt DESC")
    fun getAllPersonsWithDebts(): Flow<List<PersonWithDebts>>

    @Transaction
    @Query("SELECT * FROM persons WHERE id = :id")
    fun getPersonWithDebtsById(id: Int): Flow<PersonWithDebts?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPerson(person: PersonNote): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDrinkDebts(debts: List<DrinkDebt>)

    @Query("DELETE FROM drink_debts WHERE personId = :personId")
    suspend fun deleteDrinkDebtsByPersonId(personId: Int)

    @Delete
    suspend fun deletePerson(person: PersonNote)

    @Transaction
    suspend fun savePersonWithDebts(person: PersonNote, debts: List<DrinkDebt>) {
        if (person.id != 0) {
            // Update mode: insert/replace person details
            insertPerson(person)
            // Synchronize drink debts list: delete and insert is cleanest
            deleteDrinkDebtsByPersonId(person.id)
            val updatedDebts = debts.map { it.copy(personId = person.id) }
            insertDrinkDebts(updatedDebts)
        } else {
            // Insert mode: get new id first
            val newPersonId = insertPerson(person).toInt()
            val updatedDebts = debts.map { it.copy(personId = newPersonId) }
            insertDrinkDebts(updatedDebts)
        }
    }
}
