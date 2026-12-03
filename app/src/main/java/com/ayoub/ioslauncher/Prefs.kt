package com.ayoub.ioslauncher

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class Prefs(context: Context) {
    private val sp = context.getSharedPreferences("launcher", Context.MODE_PRIVATE)

    var columns by mutableIntStateOf(sp.getInt("columns", 4)); private set
    var iconSize by mutableFloatStateOf(sp.getFloat("iconSize", 60f)); private set
    var corner by mutableIntStateOf(sp.getInt("corner", 22)); private set
    var labels by mutableStateOf(sp.getBoolean("labels", true)); private set
    var clock by mutableStateOf(sp.getBoolean("clock", true)); private set
    var dim by mutableFloatStateOf(sp.getFloat("dim", 0.15f)); private set
    var dock by mutableStateOf(sp.getString("dock", null)?.split(",")?.filter { it.isNotBlank() }); private set

    fun setColumns(v: Int) { columns = v; sp.edit().putInt("columns", v).apply() }
    fun setIconSize(v: Float) { iconSize = v; sp.edit().putFloat("iconSize", v).apply() }
    fun setCorner(v: Int) { corner = v; sp.edit().putInt("corner", v).apply() }
    fun setLabels(v: Boolean) { labels = v; sp.edit().putBoolean("labels", v).apply() }
    fun setClock(v: Boolean) { clock = v; sp.edit().putBoolean("clock", v).apply() }
    fun setDim(v: Float) { dim = v; sp.edit().putFloat("dim", v).apply() }
    fun setDock(v: List<String>) { dock = v; sp.edit().putString("dock", v.joinToString(",")).apply() }
}
