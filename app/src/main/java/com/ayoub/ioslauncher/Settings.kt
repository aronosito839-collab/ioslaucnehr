package com.ayoub.ioslauncher

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFFF2F2F7)
private val Blue = Color(0xFF007AFF)

@Composable
fun SettingsScreen(prefs: Prefs, onClose: () -> Unit) {
    val ctx = LocalContext.current
    Column(Modifier.fillMaxSize().background(Bg).statusBarsPadding().navigationBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Ajustes", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.Black, modifier = Modifier.weight(1f))
            TextButton(onClose) { Text("Listo", color = Blue, fontSize = 17.sp, fontWeight = FontWeight.SemiBold) }
        }
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            Group("PANTALLA DE INICIO") {
                SliderRow("Columnas: ${prefs.columns}", prefs.columns.toFloat(), 3f..6f, 2) { prefs.setColumns(it.toInt()) }
                SliderRow("Tamaño de iconos: ${prefs.iconSize.toInt()}", prefs.iconSize, 44f..76f) { prefs.setIconSize(it) }
                SliderRow("Redondeo de esquinas: ${prefs.corner}%", prefs.corner.toFloat(), 0f..50f) { prefs.setCorner(it.toInt()) }
                SwitchRow("Mostrar nombres de apps", prefs.labels) { prefs.setLabels(it) }
                SwitchRow("Mostrar reloj y fecha", prefs.clock) { prefs.setClock(it) }
            }
            Group("FONDO") {
                SliderRow("Oscurecer fondo: ${(prefs.dim * 100).toInt()}%", prefs.dim, 0f..0.6f) { prefs.setDim(it) }
                ButtonRow("Cambiar fondo de pantalla") {
                    ctx.startActivity(Intent(Intent.ACTION_SET_WALLPAPER).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }
            }
            Group("SISTEMA") {
                ButtonRow("Establecer como launcher predeterminado") {
                    ctx.startActivity(Intent(Settings.ACTION_HOME_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }
                ButtonRow("Ajustes de Android") {
                    ctx.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }
            }
            Text(
                "Consejo: mantén pulsada la pantalla de inicio para abrir estos ajustes. " +
                    "Mantén pulsada una app para fijarla al dock.",
                color = Color.Gray, fontSize = 13.sp, modifier = Modifier.padding(8.dp)
            )
        }
    }
}

@Composable
private fun Group(title: String, content: @Composable ColumnScope.() -> Unit) {
    Text(title, color = Color.Gray, fontSize = 13.sp, modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 6.dp))
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color.White), content = content)
}

@Composable
private fun SwitchRow(label: String, value: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), color = Color.Black, fontSize = 16.sp)
        Switch(value, onChange, colors = SwitchDefaults.colors(checkedTrackColor = Color(0xFF34C759), checkedThumbColor = Color.White))
    }
    HorizontalDivider(Modifier.padding(start = 16.dp), color = Color(0xFFE5E5EA))
}

@Composable
private fun SliderRow(label: String, value: Float, range: ClosedFloatingPointRange<Float>, steps: Int = 0, onChange: (Float) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text(label, color = Color.Black, fontSize = 16.sp)
        Slider(value, onChange, valueRange = range, steps = steps, colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = Blue))
    }
    HorizontalDivider(Modifier.padding(start = 16.dp), color = Color(0xFFE5E5EA))
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun ButtonRow(label: String, onClick: () -> Unit) {
    Text(
        label, color = Blue, fontSize = 16.sp,
        modifier = Modifier.fillMaxWidth().combinedClickable(onClick = onClick).padding(16.dp)
    )
    HorizontalDivider(Modifier.padding(start = 16.dp), color = Color(0xFFE5E5EA))
}
