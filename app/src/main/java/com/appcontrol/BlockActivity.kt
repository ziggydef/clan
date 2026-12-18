package com.appcontrol
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
class BlockActivity:ComponentActivity() {
 companion object { const val EXTRA_PACKAGE="blocked_package" }
 override fun onCreate(savedInstanceState:Bundle?) {
  super.onCreate(savedInstanceState)
  val pkg=intent.getStringExtra(EXTRA_PACKAGE).orEmpty()
  val info=runCatching { packageManager.getApplicationInfo(pkg,0) }.getOrNull() ?: return finish()
  val label=packageManager.getApplicationLabel(info).toString()
  setContent {
   MaterialTheme(colorScheme=darkColorScheme(primary=Color(0xFFFF3548),background=Color(0xFF09090D))) {
    Column(Modifier.fillMaxSize().background(Color(0xFF09090D)).padding(28.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center) {
     Text("APP CONTROL",color=Color(0xFFFF3548),fontSize=14.sp,fontWeight=FontWeight.Bold)
     Spacer(Modifier.height(28.dp))
     Text("ДОСТУП ОГРАНИЧЕН",color=Color.White,fontSize=24.sp,fontWeight=FontWeight.Black)
     Spacer(Modifier.height(12.dp)); Text(label,color=Color.LightGray,fontSize=18.sp)
     Spacer(Modifier.height(12.dp)); Text("Приложение находится в вашем списке блокировки.",color=Color.Gray)
     Spacer(Modifier.height(32.dp))
     Button(onClick={
      startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); finish()
     },colors=ButtonDefaults.buttonColors(containerColor=Color(0xFFFF3548)),shape=RoundedCornerShape(14.dp),modifier=Modifier.fillMaxWidth().height(54.dp)) { Text("НА ГЛАВНЫЙ ЭКРАН") }
     Spacer(Modifier.height(12.dp))
     Text("Снять блокировку можно в APP CONTROL.",color=Color.Gray,fontSize=12.sp)
    }
   }
  }
 }
}
