package com.appcontrol
import android.content.Context
object BlockStore {
 private const val PREFS = "app_control"
 private const val KEY = "blocked_packages"
 fun blocked(c: Context): Set<String> = c.getSharedPreferences(PREFS,0).getStringSet(KEY, emptySet())?.toSet() ?: emptySet()
 fun setBlocked(c: Context,p:String,on:Boolean) {
  val s=blocked(c).toMutableSet()
  if(on) s.add(p) else s.remove(p)
  c.getSharedPreferences(PREFS,0).edit().putStringSet(KEY,s).apply()
 }
}
