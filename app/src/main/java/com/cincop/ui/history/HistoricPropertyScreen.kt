package com.cincop.ui.history
import androidx.compose.foundation.layout.*; import androidx.compose.foundation.lazy.LazyColumn; import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons; import androidx.compose.material.icons.filled.ChevronLeft; import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*; import androidx.compose.runtime.*; import androidx.compose.ui.Modifier; import androidx.compose.ui.graphics.Color; import androidx.compose.ui.unit.dp
import androidx.navigation.NavController; import androidx.hilt.navigation.compose.hiltViewModel; import kotlinx.coroutines.launch
@dagger.hilt.android.lifecycle.HiltViewModel
class HistPropVM @javax.inject.Inject constructor(private val repo: com.cincop.repo.Repo): androidx.lifecycle.ViewModel(){
  var events by androidx.compose.runtime.mutableStateOf<List<com.cincop.data.Event>>(emptyList()); private set
  fun load(pid: Long, year: Int) { androidx.lifecycle.viewModelScope.launch { repo.yearEvents(pid, year).collect { events = it } } }
}
@Composable
fun HistoricPropertyScreen(nav: NavController, yearInit:Int, pid:Long){
  val vm: HistPropVM = hiltViewModel(); var year by remember { mutableStateOf(yearInit) }; LaunchedEffect(pid, year){ vm.load(pid, year) }; var sel by remember { mutableStateOf(setOf<String>()) }
  Scaffold(topBar = { TopAppBar(title={ Text("Histórico — ${'$'}year") }, navigationIcon={ IconButton(onClick={ year -= 1 }){ Icon(Icons.Default.ChevronLeft,null) } }, actions={ IconButton(onClick={ year += 1 }){ Icon(Icons.Default.ChevronRight,null) } }) }){ inner ->
    Column(Modifier.fillMaxSize().padding(inner).padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)){
      Text("Calendario ${'$'}year", style=MaterialTheme.typography.titleMedium)
      (1..12).chunked(3).forEach { row -> Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)){ row.forEach { m -> val status = listOf("Pagado","Impago").random(); val color = if(status=="Pagado") Color(0xFF2E7D32) else Color(0xFFB71C1C); OutlinedCard(Modifier.weight(1f)){ Column(Modifier.padding(8.dp)){ Text(java.time.Month.of(m).name.take(3)+" • "+status, color=color) } } } } }
      Divider(); Text("Eventos ${'$'}year", style=MaterialTheme.typography.titleMedium)
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)){ listOf("PAYMENT","RENT_INCREASE","TENANT_IN","TENANT_OUT","PURCHASE","REPAIR","DOCUMENT_ADDED").forEach{ t -> val selected = sel.contains(t); FilterChip(selected=selected, onClick={ sel = if(selected) sel - t else sel + t }, label={ Text(t) }) } }
      LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)){ val list = if(sel.isEmpty()) vm.events else vm.events.filter{ sel.contains(it.type) }; items(list){ e -> ListItem(headlineContent={ Text("${e.year}-${"%02d".format(e.month)} • ${e.type}") }, supportingContent={ Text(e.note ?: (e.amount?.let{ "Importe: %.2f €".format(it) } ?: "")) }) } }
    }
  }
}