package com.appcontrol
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
private data class Entry(val label:String,val pkg:String)
class MainActivity:ComponentActivity() {
 override fun onCreate(savedInstanceState:Bundle?) {
  super.onCreate(savedInstanceState)
  setContent { Screen(
   enabled={ serviceEnabled() },
   settings={ startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) },
   apps={ getApps() },
   blocked={ BlockStore.blocked(this) },
   toggle={p,on->BlockStore.setBlocked(this,p,on)}
  ) }
 }
 private fun serviceEnabled():Boolean {
  val key=packageName + "/" + AppBlockAccessibilityService::class.java.name
  return Settings.Secure.getString(contentResolver,Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES).orEmpty().split(':').any{it.equals(key,true)}
 }
 private fun getApps():List<Entry> {
  val i=Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
  return packageManager.queryIntentActivities(i,0).map{Entry(it.loadLabel(packageManager).toString(),it.activityInfo.packageName)}
   .filter{it.pkg!=packageName}.distinctBy{it.pkg}.sortedBy{it.label.lowercase()}
 }
}
@Composable private fun Screen(enabled:()->Boolean,settings:()->Unit,apps:()->List<Entry>,blocked:()->Set<String>,toggle:(String,Boolean)->Unit) {
 var active by remember{mutableStateOf(enabled())}
 var list by remember{mutableStateOf(apps())}
 var selected by remember{mutableStateOf(blocked())}
 var query by remember{mutableStateOf("")}
 LaunchedEffect(Unit) { while(true) { active=enabled(); selected=blocked(); kotlinx.coroutines.delay(1000) } }
 val shown=list.filter{it.label.contains(query,true)||it.pkg.contains(query,true)}
 MaterialTheme(colorScheme=darkColorScheme(primary=Color(0xFFFF3548),background=Color(0xFF09090D),surface=Color(0xFF17171F))) {
  Column(Modifier.fillMaxSize().background(Color(0xFF09090D)).padding(18.dp)) {
   Text("APP CONTROL",color=Color(0xFFFF3548),fontSize=13.sp,fontWeight=FontWeight.Black)
   Spacer(Modifier.height(8.dp)); Text("Контроль приложений",color=Color.White,fontSize=26.sp,fontWeight=FontWeight.Bold)
   Text("Без Root и Shizuku",color=Color.Gray,fontSize=13.sp)
   Spacer(Modifier.height(18.dp))
   Card(colors=CardDefaults.cardColors(containerColor=Color(0xFF17171F)),shape=RoundedCornerShape(16.dp)) {
    Column(Modifier.padding(14.dp)) {
     Text(if(active)"Служба активна" else "Требуется разрешение",color=Color.White,fontWeight=FontWeight.Bold)
     Text(if(active)"Блокировки применяются" else "Включите Accessibility в настройках",color=Color.Gray,fontSize=12.sp)
     Spacer(Modifier.height(8.dp))
     Button(onClick=settings,modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Color(0xFFFF3548))) { Text("НАСТРОИТЬ СЛУЖБУ") }
    }
   }
   Spacer(Modifier.height(14.dp))
   OutlinedTextField(query,{query=it},modifier=Modifier.fillMaxWidth(),singleLine=true,placeholder={Text("Поиск приложения…")})
   Spacer(Modifier.height(10.dp))
   Row(verticalAlignment=Alignment.CenterVertically) {
    Text("ПРИЛОЖЕНИЯ",color=Color.Gray,fontSize=11.sp,modifier=Modifier.weight(1f))
    Text(selected.size.toString()+" заблокировано",color=Color(0xFFFF6573),fontSize=12.sp)
   }
   LazyColumn(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(7.dp)) {
    items(shown,key={it.pkg}) { a->
     Row(Modifier.fillMaxWidth().background(Color(0xFF17171F),RoundedCornerShape(13.dp)).padding(12.dp),verticalAlignment=Alignment.CenterVertically) {
      Column(Modifier.weight(1f)) { Text(a.label,color=Color.White,fontWeight=FontWeight.SemiBold); Text(a.pkg,color=Color.Gray,fontSize=10.sp) }
      Switch(checked=a.pkg in selected,onCheckedChange={toggle(a.pkg,it);selected=blocked()})
     }
    }
   }
   Text("Блокировка хранится до ручного отключения. Служба Accessibility должна оставаться включённой.",color=Color.Gray,fontSize=10.sp)
  }
 }
}
