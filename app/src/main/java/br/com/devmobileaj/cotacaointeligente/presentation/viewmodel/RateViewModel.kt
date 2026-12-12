package br.com.devmobileaj.cotacaointeligente.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.devmobileaj.cotacaointeligente.data.repository.CurrencyRepositoryImpl
import br.com.devmobileaj.cotacaointeligente.domain.Moeda
import br.com.devmobileaj.cotacaointeligente.domain.usecase.RateUseCase
import br.com.devmobileaj.cotacaointeligente.presentation.uistate.UiStateRate
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.Collections.emptyList
import javax.inject.Inject

@HiltViewModel
class RateViewModel @Inject constructor(private val useCase: RateUseCase, private val currencyRepositoryImpl: CurrencyRepositoryImpl) : ViewModel(){

       private val _state = MutableStateFlow<UiStateRate>(UiStateRate.Loading)
       var state : StateFlow<UiStateRate> = _state


      fun getRates(base: String = "BRL"){
          viewModelScope.launch {
               _state.value = UiStateRate.Loading
               try {
                   val list = useCase.invoke(base)
                   _state.value = UiStateRate.OnSucess(list)

                   if(list.isNotEmpty()){
                       currencyRepositoryImpl.salvar(list)
                   }
               }catch (ex: Exception){
                   _state.value = UiStateRate.OnError("Erro ao buscar dados: ${ex.localizedMessage}")
               }
          }
      }
}



