package br.com.devmobileaj.cotacaointeligente.presentation.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import br.com.devmobileaj.cotacaointeligente.domain.Moeda
import br.com.devmobileaj.cotacaointeligente.presentation.components.ItemCurrency
import br.com.devmobileaj.cotacaointeligente.presentation.components.ItemSkeletonLisCurrency
import br.com.devmobileaj.cotacaointeligente.presentation.navigation.StateScreen
import br.com.devmobileaj.cotacaointeligente.presentation.ui.theme.VerdeDark
import br.com.devmobileaj.cotacaointeligente.presentation.uistate.UiStateRate
import br.com.devmobileaj.cotacaointeligente.presentation.viewmodel.RateViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Home(navController: NavController, rateViewModel: RateViewModel = hiltViewModel()){


    var stateCurrency by remember { mutableStateOf("BRL") }

    LaunchedEffect(stateCurrency) {
        rateViewModel.getRates(stateCurrency)
    }


    val uiStateRate by rateViewModel.state.collectAsState()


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
                onClick = {navController.navigate(StateScreen.ANALISE)},
                containerColor = VerdeDark,
                contentColor = Color.White
            ) {
                Row(
                    modifier = Modifier.padding(16.dp)

                ) {
                    Icon(imageVector = Icons.Filled.AutoAwesome, contentDescription = "")
                    Text(
                        "Analisar com IA",
                        fontSize = 18.sp,
                        modifier = Modifier.padding(start = 10.0.dp, end = 10.dp)
                    )
                }
            }
        }
    ) { innerPadding ->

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
                     fontSize = 18.sp,
                     fontWeight = FontWeight.Bold,
                     modifier = Modifier.fillMaxWidth().background(Color.LightGray, shape = RoundedCornerShape(topEnd = 8.dp, topStart = 8.dp)).padding(16.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth().background(Color.LightGray, shape = RoundedCornerShape(bottomEnd = 8.dp, bottomStart = 8.dp)).padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {

                    OutlinedButton(
                        onClick = {
                            stateCurrency = "BRL"
                        },
                        colors = ButtonDefaults.buttonColors(
                             containerColor = VerdeDark,
                             contentColor = Color.White
                        )

                    ) {
                        Text("BRL")
                    }

                    OutlinedButton(
                        onClick = {
                            stateCurrency = "USD"
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VerdeDark,
                            contentColor = Color.White
                        )
                    ) {
                        Text("USD")
                    }

                    OutlinedButton(
                        onClick = {
                            stateCurrency = "EUR"
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VerdeDark,
                            contentColor = Color.White
                        )
                    ) {
                        Text("EUR")
                    }

                }
            }


            when(uiStateRate){
                 is UiStateRate.Loading -> {

                     LazyColumn(
                          modifier = Modifier.fillMaxSize()
                     ) {
                          items(10){
                              ItemSkeletonLisCurrency()
                          }
                     }

                 }
                 is UiStateRate.OnSucess -> {
                    val listRate = (uiStateRate as UiStateRate.OnSucess).list as MutableList<Moeda>

                     LazyColumn(
                         modifier = Modifier.fillMaxSize()
                     ) {

                         items(listRate){ item->
                             ItemCurrency(modifier = Modifier.padding(8.dp), item = item)
                         }

                     }
                 }
                 is UiStateRate.OnError -> {
                     val msg = (uiStateRate as UiStateRate.OnError).mensage
                     Text(
                         text = msg,
                         modifier = Modifier.fillMaxWidth().padding(16.dp).background(Color.Red, shape = RoundedCornerShape(8.dp)),
                         color = Color.White,
                         fontSize = 18.sp
                     )
                 }

            }
        }

    }

}