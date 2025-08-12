package com.cincop.ui.home
import androidx.compose.foundation.layout.*; import androidx.compose.foundation.lazy.LazyColumn; import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons; import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*; import androidx.compose.runtime.*; import androidx.compose.ui.Modifier; import androidx.compose.ui.graphics.Color; import androidx.compose.ui.unit.dp
import androidx.navigation.NavController; import androidx.hilt.navigation.compose.hiltViewModel
import java.time.LocalDate; import java.time.YearMonth; import kotlinx.coroutines.launch
@Composable
fun HomeScreen(nav: NavController, vm: HomeViewModel = hiltViewModel()){
  val items by vm.ui.collectAsState()
  var show by remember { mutableStateOf(false) }; var amount by remember { mutableStateOf("") }
  var date by remember { mutableStateOf(LocalDate.now()) }; var ym by remember { mutableStateOf(YearMonth.now()) }; var pid by remember { mutableStateOf(0L) }
  val scope = rememberCoroutineScope(); val snackbarHostState = remember { SnackbarHostState() }
  Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }, topBar = { TopAppBar(title={ Text("Inmuebles") }, actions={ IconButton(onClick={ if(items.firstOrNull()!=null) nav.navigate("historic/${java.time.Year.now().value}/${items.first().property.id}") }){ Icon(Icons.Default.History,null) }; TextButton(onClick={ vm.addDemo() }){ Text("Añadir demo") } }) }){ inner ->
    LazyColumn(Modifier.fillMaxSize().padding(inner).padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)){
      items(items){ itx -> ElevatedCard(onClick={ nav.navigate("detail/${itx.property.id}") }){
          Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)){
            Text(itx.property.title, style=MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)){
              AssistChip(onClick={}, label={ Text(YearMonth.now().toString()) })
              val paid = itx.monthStatus=="Pagado"
              SuggestionChip(onClick={}, label={ Text(itx.monthStatus) }, colors=SuggestionChipDefaults.suggestionChipColors(containerColor= if(paid) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)))
              Button(onClick={ show=true; ym=YearMonth.now(); amount=itx.property.price.toString(); pid=itx.property.id }, enabled=!paid){ Text("Pagado") }
            }
            if(itx.arrears.isNotEmpty()){ Divider(); Text("Atrasos:"); itx.arrears.take(6).forEach { a -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)){ Text("• "+a.toString()); TextButton(onClick={ show=true; ym=a; amount=itx.property.price.toString(); pid=itx.property.id }){ Text("Pagado") } } } }
          }
      } }
    }
  }
  if(show){
    AlertDialog(onDismissRequest={ show=false },
      confirmButton={ TextButton(onClick={ amount.replace(',','.').toDoubleOrNull()?.let{ scope.launch{ vm.pay(pid, ym, it, date); snackbarHostState.showSnackbar("Pago registrado") } }; show=false }){ Text("Confirmar") } },
      dismissButton={ TextButton(onClick={ show=false }){ Text("Cancelar") } },
      title={ Text("Confirmar pago") },
      text={ Column(verticalArrangement = Arrangement.spacedBy(8.dp)){ Text("Mes: ${'$'}ym"); OutlinedTextField(value=amount, onValueChange={ amount=it }, label={ Text("Importe (€)") }); OutlinedTextField(value=date.toString(), onValueChange={ v-> runCatching{ LocalDate.parse(v) }.onSuccess{ date=it } }, label={ Text("Fecha (yyyy-MM-dd)") }); Text("Se registrará incluso si es parcial.") } }
    )
  }
}