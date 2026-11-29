package br.com.devmobileaj.cotacaointeligente.data.local

import androidx.room3.Dao
import androidx.room3.Insert
import br.com.devmobileaj.cotacaointeligente.domain.Moeda

@Dao
interface CurrencyDao {

    @Insert
    suspend fun salvar(currency: Moeda)

}