package br.com.devmobileaj.cotacaointeligente.domain

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "currency")
data class Moeda(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val data: String,
    val simbolo: String,
    val cotacao: String,
    val valor: Double,
)
