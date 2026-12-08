package br.com.devmobileaj.cotacaointeligente.data.local

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import br.com.devmobileaj.cotacaointeligente.domain.Moeda

@Dao
interface CurrencyDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun salvar(currency: List<Moeda>)

    @Query("SELECT * FROM currency ORDER BY data DESC")
    suspend fun getCurrencies(): List<Moeda>


}