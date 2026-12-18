package com.appcontrol
import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
class AppBlockAccessibilityService: AccessibilityService() {
 private var last:String?=null
 private var lastAt=0L
 override fun onAccessibilityEvent(e:AccessibilityEvent?) {
  val p=e?.packageName?.toString() ?: return
  if(p==packageName || p=="com.android.systemui") return
  if(p !in BlockStore.blocked(this)) { if(last==p) last=null; return }
  val now=System.currentTimeMillis()
  if(last==p && now-lastAt<1800L) return
  last=p; lastAt=now
  val i=Intent(this,BlockActivity::class.java).apply {
   addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS)
   putExtra(BlockActivity.EXTRA_PACKAGE,p)
  }
  runCatching { startActivity(i) }
 }
 override fun onInterrupt()=Unit
}
