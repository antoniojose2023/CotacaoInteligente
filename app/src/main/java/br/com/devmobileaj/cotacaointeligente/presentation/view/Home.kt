package br.com.devmobileaj.cotacaointeligente.presentation.view

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import br.com.devmobileaj.cotacaointeligente.domain.Moeda
import br.com.devmobileaj.cotacaointeligente.presentation.components.ItemCurrency
import br.com.devmobileaj.cotacaointeligente.presentation.navigation.StateScreen
import br.com.devmobileaj.cotacaointeligente.presentation.viewmodel.CurrencyViewModel
import br.com.devmobileaj.cotacaointeligente.presentation.viewmodel.RateViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Home(navController: NavController, rateViewModel: RateViewModel = hiltViewModel()){

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Cotação Inteligente",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {navController.navigate(StateScreen.ANALISE)}
            ) {
                Row(
                    modifier = Modifier.padding(16.dp)

                ) {
                    Icon(imageVector = Icons.Filled.GraphicEq, contentDescription = "")
                    Text(
                        "Analisar",
                        fontSize = 18.sp,
                        modifier = Modifier.padding(start = 10.0.dp, end = 10.dp)
                    )
                }
            }
        }
    ) { innerPadding ->

        var currency by remember { mutableStateOf(emptyList<Moeda>()) }
        var stateCurrency by remember { mutableStateOf("BRL") }

        //Dados locais com room
        val currencyViewModel = hiltViewModel<CurrencyViewModel>()

        rateViewModel.getRates(stateCurrency)

        //Dados da Api
        currency = rateViewModel.state.collectAsState(emptyList<Moeda>()).value

        LaunchedEffect(Unit) {
            delay(2500.milliseconds)
        }

        Log.i("TAG", "Home: "+currency.size)

        if(currency.isNotEmpty()){
               currency.forEach{ it ->
                    currencyViewModel.salvar(it)
               }
        }

        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            Column(
                modifier = Modifier.padding(16.dp)

            ) {

                Text(
                    "Filtros por moeda",
                    modifier = Modifier.fillMaxWidth().background(Color.White, shape = RoundedCornerShape(8.dp)).padding(16.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth().background(Color.White, shape = RoundedCornerShape(8.dp)).padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {

                    OutlinedButton(
                        onClick = {
                            stateCurrency = "BRL"
                            rateViewModel.getRates(stateCurrency)
                            //navController.navigate(StateScreen.HOME)
                        }

                    ) {
                        Text("BRL")
                    }

                    OutlinedButton(
                        onClick = {
                            stateCurrency = "USD"
                            rateViewModel.getRates(stateCurrency)
                            //navController.navigate(StateScreen.HOME)
                        }
                    ) {
                        Text("USD")
                    }

                    OutlinedButton(
                        onClick = {
                            stateCurrency = "EUR"
                            rateViewModel.getRates(stateCurrency)
                            //navController.navigate(StateScreen.HOME)
                        }
                    ) {
                        Text("EUR")
                    }

                }
            }

            LazyColumn(
                 modifier = Modifier.fillMaxSize()
            ) {

                items(currency){ item->
                     ItemCurrency(modifier = Modifier.padding(8.dp), item = item)
                }

            }

        }

    }

}