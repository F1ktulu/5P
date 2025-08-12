package com.cincop.ui.detail
import androidx.compose.foundation.layout.*; import androidx.compose.material.icons.Icons; import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*; import androidx.compose.runtime.*; import androidx.compose.ui.Modifier; import androidx.compose.ui.graphics.Color; import androidx.compose.ui.unit.dp
import androidx.navigation.NavController; import androidx.hilt.navigation.compose.hiltViewModel; import androidx.compose.runtime.LaunchedEffect
import androidx.activity.compose.rememberLauncherForActivityResult; import androidx.activity.result.contract.ActivityResultContracts
@Composable
fun DocumentAddDialog(onDismiss: ()->Unit, onSave: (type:String, title:String, uri:String, date:String, relType:String?, relId:String?)->Unit){
  var type by remember { mutableStateOf("CONTRACT") }; var title by remember { mutableStateOf("") }; var uri by remember { mutableStateOf("content://") }
  var date by remember { mutableStateOf(java.time.LocalDate.now().toString()) }; var relType by remember { mutableStateOf("PROPERTY") }; var relId by remember { mutableStateOf("") }
  val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()){ u -> if(u!=null) uri = u.toString() }
  AlertDialog(onDismissRequest=onDismiss, confirmButton={ TextButton(onClick={ onSave(type,title,uri,date, relType, relId.ifBlank{ null }); onDismiss() }){ Text("Guardar") } }, dismissButton={ TextButton(onClick=onDismiss){ Text("Cancelar") } }, title={ Text("Nuevo documento") },
    text={ Column(verticalArrangement = Arrangement.spacedBy(8.dp)){ OutlinedTextField(value=type, onValueChange={ type=it }, label={ Text("Tipo (CONTRACT/INVOICE/OTHER)") }); OutlinedTextField(value=title, onValueChange={ title=it }, label={ Text("Título") }); Row(horizontalArrangement = Arrangement.spacedBy(8.dp)){ OutlinedTextField(value=uri, onValueChange={ uri=it }, modifier=Modifier.weight(1f), label={ Text("Archivo (URI)") }); TextButton(onClick={ picker.launch(arrayOf("application/pdf","image/*")) }){ Text("Seleccionar") } }; OutlinedTextField(value=date, onValueChange={ date=it }, label={ Text("Fecha (yyyy-MM-dd)") }); OutlinedTextField(value=relType, onValueChange={ relType=it }, label={ Text("Vincular a (PROPERTY/TENANT/INVENTORY)") }); OutlinedTextField(value=relId?:"", onValueChange={ relId=it }, label={ Text("ID entidad (opcional)") }); Text("El documento quedará enlazado y accesible desde ambos lados.") } )
}
@Composable
fun PropertyDetailScreen(nav: NavController, id: Long){
  val vm: DetailViewModel = hiltViewModel(); LaunchedEffect(id){ vm.setProperty(id) }; var showDoc by remember { mutableStateOf(false) }
  Scaffold(topBar = { TopAppBar(title={ Text("Detalle") }) }){ inner -> Column(Modifier.fillMaxSize().padding(inner).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)){
      Text("Calendario "+java.time.Year.now().value, style=MaterialTheme.typography.titleMedium)
      (1..12).chunked(3).forEach { row -> Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)){ row.forEach { m ->
            val status = listOf("Pagado","Impago","Pagado").random(); val color = if(status=="Pagado") Color(0xFF2E7D32) else Color(0xFFB71C1C)
            OutlinedCard(Modifier.weight(1f)){ Column(Modifier.padding(8.dp)){ Text(java.time.Month.of(m).name.take(3)+" • "+status, color=color); Row(horizontalArrangement = Arrangement.spacedBy(4.dp)){ Icon(Icons.Default.Person,null); Icon(Icons.Default.PersonOff,null); Icon(Icons.Default.Payments,null) } } }
      } } }
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)){ Button(onClick={ showDoc = true }){ Text("Añadir documento") }; Button(onClick={ nav.navigate("historic/"+java.time.Year.now().value+"/"+id) }){ Text("Ver histórico") } }
      if(showDoc){ DocumentAddDialog(onDismiss={ showDoc=false }, onSave={ t,ti,u,d,rt,rid -> vm.addDocument(t,ti,u,d, rt, rid?.toLongOrNull()) }) }
  } }
}