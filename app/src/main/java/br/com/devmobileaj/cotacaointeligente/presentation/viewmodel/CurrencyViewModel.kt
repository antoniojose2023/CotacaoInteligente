package br.com.devmobileaj.cotacaointeligente.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.devmobileaj.cotacaointeligente.data.repository.CurrencyRepositoryImpl
import br.com.devmobileaj.cotacaointeligente.domain.Moeda
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CurrencyViewModel @Inject constructor(val currencyRepositoryImpl: CurrencyRepositoryImpl) : ViewModel() {
        fun salvar(currency: Moeda){
           viewModelScope.launch {
               currencyRepositoryImpl.salvar(currency)
           }
    }

}