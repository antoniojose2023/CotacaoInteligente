package br.com.devmobileaj.cotacaointeligente.data.repository

import br.com.devmobileaj.cotacaointeligente.data.local.CurrencyDao
import br.com.devmobileaj.cotacaointeligente.domain.Moeda
import javax.inject.Inject

class CurrencyRepositoryImpl @Inject constructor(private val currencyDao: CurrencyDao) {
    suspend fun salvar(currencies: List<Moeda>){
        return currencyDao.salvar(currencies)
    }

    suspend fun getCurrencies(): List<Moeda>{
        return currencyDao.getCurrencies()
    }

}