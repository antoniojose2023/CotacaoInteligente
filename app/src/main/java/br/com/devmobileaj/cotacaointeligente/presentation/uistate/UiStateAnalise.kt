package br.com.devmobileaj.cotacaointeligente.presentation.uistate

open class UiStateAnalise{
    object Loading: UiStateAnalise()
    data class OnSuccess(val relatorio: String): UiStateAnalise()
    data class OnError(val mensage: String): UiStateAnalise()
}
