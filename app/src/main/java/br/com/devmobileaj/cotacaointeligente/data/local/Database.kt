package br.com.devmobileaj.cotacaointeligente.data.local

import androidx.room3.Database
import androidx.room3.RoomDatabase
import br.com.devmobileaj.cotacaointeligente.domain.Moeda

@Database(entities = [Moeda::class], version = 1)
abstract class Database: RoomDatabase() {
     abstract fun currencyDao(): CurrencyDao
}