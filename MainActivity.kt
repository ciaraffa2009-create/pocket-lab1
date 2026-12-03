package com.pocketlab.app

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorManager
import android.hardware.camera2.CameraManager
import android.os.Build
import android.os.Bundle
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val bg = Color(0xFF0A0D0B)
private val panel = Color(0xFF151B17)
private val neon = Color(0xFF69F0AE)
private val muted = Color(0xFF9BAAA0)

class MainActivity : ComponentActivity() {
    private var flashOn = false
    private val requestPerms = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { PocketLabUI(this) }
    }
    fun toggleFlash(): Boolean {
        return try {
            val cm = getSystemService(Context.CAMERA_SERVICE) as CameraManager
            val id = cm.cameraIdList.firstOrNull { cm.getCameraCharacteristics(it).get(android.hardware.camera2.CameraCharacteristics.FLASH_INFO_AVAILABLE) == true } ?: return false
            flashOn = !flashOn; cm.setTorchMode(id, flashOn); flashOn
        } catch (_: Exception) { false }
    }
    fun buzz() {
        try { if (Build.VERSION.SDK_INT >= 31) (getSystemService(VibratorManager::class.java)).defaultVibrator.vibrate(android.os.VibrationEffect.createOneShot(180, 90)) else (getSystemService(VIBRATOR_SERVICE) as Vibrator).vibrate(180) } catch (_: Exception) {}
    }
}

@Composable fun PocketLabUI(activity: MainActivity) {
    var tab by remember { mutableStateOf("Home") }
    var flash by remember { mutableStateOf(false) }
    var simRunning by remember { mutableStateOf(false) }
    var attempts by remember { mutableIntStateOf(0) }
    var pin by remember { mutableStateOf("") }
    var logs by remember { mutableStateOf(listOf("PocketLab session initialized")) }
    val tabs = listOf("Home", "Radio", "Tools", "Attack Lab", "Diagnostics", "History", "Settings")
    MaterialTheme(colorScheme = darkColorScheme(primary = neon, background = bg, surface = panel, onSurface = Color.White)) {
        Scaffold(containerColor = bg, topBar = { Column(Modifier.fillMaxWidth().background(bg).padding(18.dp)) {
            Text("POCKETLAB", color = neon, fontSize = 23.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp)
            Text("PORTABLE HARDWARE & SECURITY LAB", color = muted, fontSize = 10.sp, letterSpacing = 1.5.sp)
        } }, bottomBar = { NavigationBar(containerColor = panel) {
            tabs.take(5).forEach { label -> NavigationBarItem(selected = tab == label, onClick = { tab = label }, icon = { Icon(when(label){"Home"->Icons.Default.Home;"Radio"->Icons.Default.Bluetooth;"Tools"->Icons.Default.Build;"Attack Lab"->Icons.Default.Security;else->Icons.Default.Info}, label) }, label = { Text(label, fontSize = 10.sp) }) }
        } }) { padding ->
            LazyColumn(Modifier.padding(padding).fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item { Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) { tabs.drop(5).forEach { TextButton(onClick={tab=it}) { Text(it, color=neon) } } } }
                when(tab) {
                    "Home" -> {
                        item { CardBox("SYSTEM STATUS", "Android ${Build.VERSION.RELEASE} • API ${Build.VERSION.SDK_INT}\n${Build.MANUFACTURER} ${Build.MODEL}", "ONLINE") }
                        item { Text("QUICK TOOLS", color=neon, fontWeight=FontWeight.Bold) }
                        item { CardBox("Flashlight", if(flash) "Torch enabled" else "Torch ready", if(flash) "ON" else "OFF", action = { flash = activity.toggleFlash() }) }
                        item { CardBox("Vibration test", "Tap to test vibration motor", "TEST", action = { activity.buzz(); logs = logs + "Vibration test" }) }
                        item { CardBox("Attack Lab", "Offline authentication-defense simulations", "SIMULATION", action={tab="Attack Lab"}) }
                    }
                    "Radio" -> {
                        item { CardBox("Bluetooth LE", "BLE scan integration placeholder: permission-gated scanning is not implemented in this starter.", "NOT IMPLEMENTED") }
                        item { CardBox("NFC", if(activity.packageManager.hasSystemFeature(PackageManager.FEATURE_NFC)) "NFC hardware detected. Tag reading is not yet implemented." else "NFC hardware not detected", "CHECK") }
                    }
                    "Tools" -> {
                        item { CardBox("Sensors", "Detected sensors available on this device", "DEVICE") }
                        val sm = activity.getSystemService(Context.SENSOR_SERVICE) as SensorManager
                        val sensors = sm.getSensorList(Sensor.TYPE_ALL).map { "${it.name} • ${it.vendor}" }.distinct()
                        items(sensors.take(60)) { s -> Text(s, color=Color.White, modifier=Modifier.fillMaxWidth().background(panel, RoundedCornerShape(10.dp)).padding(12.dp), fontSize=12.sp) }
                        item { CardBox("USB / OTG", "Connect a compatible accessory. USB enumeration and serial terminal are not yet implemented.", "INFO") }
                        item { CardBox("Infrared", "IR blaster/accessory compatibility check is not implemented. Phones without IR hardware require an external accessory.", "INFO") }
                    }
                    "Attack Lab" -> {
                        item { CardBox("OFFLINE SIMULATION", "This lab simulates authentication defenses locally. It does not target or send attempts to real devices.", "SAFE MODE") }
                        item { Text("PIN STRENGTH CHECK", color=neon, fontWeight=FontWeight.Bold) }
                        item { OutlinedTextField(value=pin, onValueChange={pin=it.filter(Char::isDigit).take(12)}, label={Text("Enter sample PIN (not stored)")}, modifier=Modifier.fillMaxWidth(), colors=OutlinedTextFieldDefaults.colors(focusedBorderColor=neon, unfocusedBorderColor=muted, focusedTextColor=Color.White, unfocusedTextColor=Color.White)) }
                        item { Button(onClick={ logs=logs+"PIN analyzed: ${pin.length} digits; ${if(pin.length<6) "weak length" else "length acceptable"}" }, colors=ButtonDefaults.buttonColors(containerColor=neon, contentColor=bg)) { Text("Analyze sample") } }
                        item { Text("DEFENSE / LOCKOUT SIMULATOR", color=neon, fontWeight=FontWeight.Bold) }
                        item { CardBox("Simulation controls", "Attempts simulated: $attempts\nState: ${if(simRunning) "RUNNING" else "STOPPED"}", if(simRunning) "STOP" else "START", action={simRunning=!simRunning; if(!simRunning) attempts=0}) }
                        item { Button(onClick={if(simRunning){attempts++; if(attempts>=5) simRunning=false; logs=logs+"Offline simulated attempt $attempts"}}, colors=ButtonDefaults.buttonColors(containerColor=panel)) { Text("Simulate one event", color=neon) } }
                        item { Text("Example policy: lockout after 5 simulated failures. This is an educational model, not an Android lock-screen test.", color=muted, fontSize=12.sp) }
                    }
                    "Diagnostics" -> {
                        item { CardBox("Android & device", "Manufacturer: ${Build.MANUFACTURER}\nModel: ${Build.MODEL}\nAndroid: ${Build.VERSION.RELEASE}\nSDK: ${Build.VERSION.SDK_INT}", "INFO") }
                        item { CardBox("Network", "Connectivity diagnosis and DNS/latency tests are not implemented in this starter.", "NOT IMPLEMENTED") }
                        item { CardBox("Security audit", "Permission and device security audit is not implemented yet.", "NOT IMPLEMENTED") }
                    }
                    "History" -> { item { Text("LOCAL SESSION LOG", color=neon, fontWeight=FontWeight.Bold) }; items(logs.reversed()) { Text(it, color=Color.White, modifier=Modifier.fillMaxWidth().background(panel, RoundedCornerShape(10.dp)).padding(12.dp)) } }
                    "Settings" -> { item { CardBox("Privacy", "Starter version keeps session events in memory only. They are cleared when the app process ends.", "LOCAL") }; item { CardBox("About", "PocketLab starter • v0.1.0", "BUILD") } }
                }
            }
        }
    }
}

@Composable private fun CardBox(title: String, description: String, badge: String, action: (() -> Unit)? = null) {
    Card(colors=CardDefaults.cardColors(containerColor=panel), shape=RoundedCornerShape(16.dp), modifier=Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement=Arrangement.spacedBy(7.dp)) {
            Row(verticalAlignment=Alignment.CenterVertically, horizontalArrangement=Arrangement.SpaceBetween, modifier=Modifier.fillMaxWidth()) { Text(title, color=Color.White, fontWeight=FontWeight.Bold); Text(badge, color=neon, fontSize=10.sp, fontWeight=FontWeight.Bold) }
            Text(description, color=muted, fontSize=13.sp)
            if(action!=null) Button(onClick=action, colors=ButtonDefaults.buttonColors(containerColor=neon, contentColor=bg)) { Text(badge) }
        }
    }
}
