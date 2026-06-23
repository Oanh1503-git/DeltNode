package com.example.data

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "persons")
data class PersonNote(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val contact: String,
    val noteContent: String,
    val otherDebtDescription: String = "",
    val otherDebtAmount: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "drink_debts",
    foreignKeys = [
        ForeignKey(
            entity = PersonNote::class,
            parentColumns = ["id"],
            childColumns = ["personId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["personId"])]
)
data class DrinkDebt(
    @PrimaryKey(autoGenerate = true) val drinkId: Int = 0,
    val personId: Int,
    val productName: String,
    val price: Double,
    val quantity: Int,
    val totalPrice: Double = price * quantity
)

data class PersonWithDebts(
    @Embedded val person: PersonNote,
    @Relation(
        parentColumn = "id",
        entityColumn = "personId"
    )
    val drinkDebts: List<DrinkDebt>
) {
    val totalDrinkDebt: Double get() = drinkDebts.sumOf { it.totalPrice }
    val grandTotalDebt: Double get() = person.otherDebtAmount + totalDrinkDebt
}
