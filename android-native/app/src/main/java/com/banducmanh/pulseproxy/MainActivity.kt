package com.banducmanh.pulseproxy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : ComponentActivity() {
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  window.statusBarColor = android.graphics.Color.TRANSPARENT
  window.navigationBarColor = android.graphics.Color.TRANSPARENT
  window.decorView.systemUiVisibility =  ViewFlags.layout
  setContent { PulseApp() }
 }
}
private object ViewFlags { const val layout = 0x00000100 or 0x00000200 or 0x00000400 }
private data class ProxyRecord(val host:String,val port:Int,val protocol:String="HTTP",val country:String="—") { val address get() = host + ":" + port }
private data class Session(val id:String,val status:String="Active")

@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun PulseApp() {
 val context = LocalContext.current
 var tab by remember { mutableIntStateOf(0) }
 var query by remember { mutableStateOf("") }
 var records by remember { mutableStateOf(listOf(ProxyRecord("192.0.2.10",8080,"HTTP","Demo"),ProxyRecord("198.51.100.24",1080,"SOCKS5","Demo"),ProxyRecord("203.0.113.8",3128,"HTTP","Demo"))) }
 var selected by remember { mutableStateOf<ProxyRecord?>(null) }
 var sessions by remember { mutableStateOf(listOf(Session("PULSE-DEMO-001"))) }
 var message by remember { mutableStateOf("Local inventory only · traffic routing disabled") }
 val importFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
  if(uri!=null) runCatching {
   val raw=context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }.orEmpty()
   val added=raw.lines().mapNotNull { line ->
    val p=line.trim().split(':',',')
    if(p.size>=2) runCatching { val port=p[1].trim().toInt(); if(port in 1..65535) ProxyRecord(p[0].trim(),port,p.getOrNull(2)?.trim()?.uppercase() ?: "HTTP") else null }.getOrNull() else null
   }
   records=(records+added).distinctBy { it.address to it.protocol }
   message="Imported " + added.size + " entries; duplicates removed"
  }.onFailure { message="Import failed: " + it.message }
 }
 val exportFile=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
  if(uri!=null) runCatching {
   val arr=JSONArray()
   records.forEach { arr.put(JSONObject().put("host",it.host).put("port",it.port).put("protocol",it.protocol).put("country",it.country)) }
   context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(arr.toString(2)) }
   message="JSON export complete"
  }.onFailure { message="Export failed: " + it.message }
 }
 MaterialTheme(colorScheme=darkColorScheme(background=Color(0xFF080D1B),surface=Color(0xCC172238),primary=Color(0xFF72E4D2),secondary=Color(0xFF9D9BFF),onBackground=Color.White,onSurface=Color.White)) {
  Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0xFF081020),Color(0xFF142746),Color(0xFF090D1A))))) {
   Box(Modifier.offset((-70).dp,80.dp).size(210.dp).blur(80.dp).background(Color(0x553F9FA5),CircleShape))
   Scaffold(containerColor=Color.Transparent,topBar={
    TopAppBar(title={Column { Text("PULSEPROXY",fontWeight=FontWeight.Black,letterSpacing=2.sp); Text("EPHEMERAL · LOCAL LAB",fontSize=10.sp,color=Color(0xFF9AB1CB)) }},actions={Icon(Icons.Default.Bolt,null,tint=Color(0xFF72E4D2),modifier=Modifier.padding(end=18.dp))},colors=TopAppBarDefaults.topAppBarColors(containerColor=Color.Transparent))
   }) { pad ->
    Column(Modifier.fillMaxSize().padding(pad).padding(horizontal=16.dp)) {
     Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
      listOf("Overview","Manual IP","Sessions","Files","Logs").forEachIndexed { i,label ->
       val active=tab==i
       val bg by animateColorAsState(if(active) Color(0xFF72E4D2) else Color(0x331B2B43),label="pill")
       val inset by animateDpAsState(if(active) 16.dp else 14.dp,spring(stiffness=Spring.StiffnessMedium),label="pillpad")
       Surface(onClick={tab=i},color=bg,shape=RoundedCornerShape(50),modifier=Modifier.padding(vertical=8.dp).border(1.dp,Color(0x447EA6C7),RoundedCornerShape(50))) { Text(label,Modifier.padding(horizontal=inset,vertical=10.dp),color=if(active) Color(0xFF061522) else Color.White,fontSize=12.sp,fontWeight=FontWeight.SemiBold) }
      }
     }
     when(tab) {
      0 -> Column(verticalArrangement=Arrangement.spacedBy(12.dp)) {
       Glass { Text("LOCAL CONTROL CENTER",color=Color(0xFF8FAAC7),fontSize=11.sp); Spacer(Modifier.height(8.dp)); Text("Inventory ready",fontSize=28.sp,fontWeight=FontWeight.Bold); Text("Proxy records remain on this device.",color=Color(0xFFAAC0D8)); Spacer(Modifier.height(14.dp)); Text("RECORDS  " + records.size + "       ACTIVE SESSIONS  " + sessions.count { it.status=="Active" },color=Color(0xFF72E4D2)); Spacer(Modifier.height(8.dp)); Text("LOCAL ONLY · ROUTING DISABLED",fontSize=11.sp,color=Color(0xFF72E4D2)) }
       Glass { Text("MANUAL REFERENCE",fontWeight=FontWeight.Bold); Text(selected?.address ?: "No record selected",color=Color(0xFFAAC0D8)); TextButton(onClick={tab=1}) { Text("OPEN IP INVENTORY") } }
       Glass { Text("SAFETY NOTICE",fontWeight=FontWeight.Bold); Text("This app organizes proxy metadata only. It does not connect to servers, change your public IP, or route device traffic.",color=Color(0xFFAAC0D8),fontSize=12.sp) }
      }
      1 -> {
       OutlinedTextField(query,{query=it},Modifier.fillMaxWidth(),label={Text("Search host / protocol")},singleLine=true)
       LazyColumn(verticalArrangement=Arrangement.spacedBy(8.dp)) { items(records.filter { it.address.contains(query,true)||it.protocol.contains(query,true) },key={it.address+it.protocol}) { p -> Glass { Row(verticalAlignment=Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text(p.address,fontWeight=FontWeight.Bold); Text(p.protocol+" · "+p.country,color=Color(0xFF9AB1CB),fontSize=12.sp) }; TextButton(onClick={selected=p;message="Selected "+p.address+" for reference only"}) { Text(if(selected==p) "SELECTED" else "SELECT") } } } } }
      }
      2 -> {
       Glass { Text("ONE-TIME LOCAL SESSIONS",fontWeight=FontWeight.Bold); Text("Disposable local IDs only. No browser fingerprint or device identity changes are generated.",color=Color(0xFFAAC0D8),fontSize=12.sp); Spacer(Modifier.height(10.dp)); Button(onClick={sessions=sessions.map { if(it.status=="Active") it.copy(status="Burned") else it }+Session("PULSE-"+System.currentTimeMillis().toString().takeLast(8));message="Old session marked Burned; new local ID created"}) { Text("BURN & NEW") }; TextButton(onClick={sessions=sessions.filter { it.status!="Burned" };message="Burned session records purged"}) { Text("PURGE BURNED") } }
       LazyColumn { items(sessions,key={it.id}) { s -> Glass { Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) { Text(s.id,fontSize=12.sp); Text(s.status,color=if(s.status=="Active") Color(0xFF72E4D2) else Color(0xFFFFB86B)) } } } }
      }
      3 -> Glass {
       Text("FILE WORKSPACE",fontWeight=FontWeight.Bold); Text("Import text/CSV proxy records with Android SAF. Export local inventory as JSON.",color=Color(0xFFAAC0D8),fontSize=12.sp); Spacer(Modifier.height(12.dp))
       Button(onClick={importFile.launch(arrayOf("text/*","application/json","application/*"))},modifier=Modifier.fillMaxWidth()) { Icon(Icons.Default.FileOpen,null); Spacer(Modifier.width(8.dp)); Text("IMPORT FILE") }
       OutlinedButton(onClick={exportFile.launch("pulseproxy-export.json")},modifier=Modifier.fillMaxWidth()) { Icon(Icons.Default.FileDownload,null); Spacer(Modifier.width(8.dp)); Text("EXPORT JSON") }
       OutlinedButton(onClick={records=emptyList();message="Inventory cleared"},modifier=Modifier.fillMaxWidth()) { Text("CLEAR INVENTORY") }
      }
      else -> Glass { Text("ACTIVITY LOG",fontWeight=FontWeight.Bold); Text(message,color=Color(0xFFAAC0D8)); Text("No tunnel, forwarding engine, or IP rotation is running.",color=Color(0xFF72E4D2),fontSize=12.sp) }
     }
     Spacer(Modifier.height(10.dp)); Text(message,color=Color(0xFF8DA7C2),fontSize=10.sp,modifier=Modifier.padding(bottom=10.dp))
    }
   }
  }
 }
}
@Composable private fun Glass(content:@Composable ColumnScope.()->Unit) {
 Column(Modifier.fillMaxWidth().padding(vertical=3.dp).background(Color(0xAA17263B),RoundedCornerShape(22.dp)).border(1.dp,Color(0x557FA6C8),RoundedCornerShape(22.dp)).padding(16.dp),content=content)
}
