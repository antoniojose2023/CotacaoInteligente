package br.com.devmobileaj.cotacaointeligente.presentation.uistate

import br.com.devmobileaj.cotacaointeligente.domain.Moeda

open class UiStateRate {
    object Loading: UiStateRate()
    class OnSucess(val list: List<Moeda>): UiStateRate()
    class OnError(val mensage: String): UiStateRate()
}