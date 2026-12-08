package br.com.devmobileaj.cotacaointeligente.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.devmobileaj.cotacaointeligente.BuildConfig
import br.com.devmobileaj.cotacaointeligente.data.repository.CurrencyRepositoryImpl
import br.com.devmobileaj.cotacaointeligente.presentation.uistate.UiStateAnalise
import com.google.ai.client.generativeai.GenerativeModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AnaliseViewModel @Inject constructor(private val currencyRepository: CurrencyRepositoryImpl): ViewModel() {

     private val _analise = MutableStateFlow<UiStateAnalise>(UiStateAnalise.Loading)
     val analise: StateFlow<UiStateAnalise> = _analise

     private val generativeModel by lazy{
         GenerativeModel(
             modelName = "gemini-3.5-flash-lite",
             apiKey = BuildConfig.GEMINI_API_KEY
         )
     }


     init {
         gerarRelatorioIA()
     }

     fun gerarRelatorioIA(){
           viewModelScope.launch {
               _analise.value = UiStateAnalise.Loading

               try{
                   val listaCotacao = currencyRepository.getCurrencies()

                   if(listaCotacao.isEmpty()){
                       _analise.value = UiStateAnalise.OnError("Nenhum valor encontrado para analisar")
                       return@launch
                   }

                   val amostraDados = listaCotacao.takeLast(100).joinToString("\n"){ moeda ->
                       "moeda = ${moeda.simbolo} | cotacao = ${moeda.cotacao} | valor = ${moeda.valor} | data = ${moeda.data}"
                   }

                   val prompt = """ 
                    Você é um especialista em análise de mercados financeiros e moedas.
                    Analise o histórico de cotações abaixo salvo no banco de dados do aplicativo e gere um relatório claro e objetivo sobre tendências de mercado.

                    Histórico de Cotações:
                    $amostraDados

                    Estrutura do Relatório:
                    1. Resumo do Comportamento das Moedas.
                    2. Tendências Identificadas.
                    3. Recomendações em tópicos curtos.

                    Responda em português do Brasil com boa formatação.
                   
                   """.trimIndent()

                   val response = generativeModel.generateContent( prompt )
                   val textoRelatorio = response.text ?: "Não foi possível gerar a análise no momento."

                   _analise.value = UiStateAnalise.OnSuccess(textoRelatorio)

               }catch (ex: Exception){
                   _analise.value = UiStateAnalise.OnError("Erro ao gerar relatório com IA: ${ex.localizedMessage}")
               }

           }

     }

}