package com.winner.vpn

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Night = Color(0xFF08090D)
private val Panel = Color(0xFF12141C)
private val Red = Color(0xFFFF304F)
private val Muted = Color(0xFF858A9B)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { WinnerHome() } }
    }
}

@Composable
private fun WinnerHome() {
    var selectedMode by remember { mutableStateOf("SMART CONNECT") }
    var selectedCountry by remember { mutableStateOf("Auto • Best route") }
    var attempted by remember { mutableStateOf(false) }
    val pulse = rememberInfiniteTransition(label = "core-pulse")
    val glow by pulse.animateFloat(0.72f, 1f, infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "glow")

    Surface(Modifier.fillMaxSize(), color = Night) {
        Box(Modifier.fillMaxSize()) {
            Canvas(Modifier.fillMaxSize()) {
                drawCircle(Brush.radialGradient(listOf(Red.copy(alpha = .13f), Color.Transparent), center = Offset(size.width * .5f, size.height * .30f), radius = size.width * .72f))
                drawCircle(Brush.radialGradient(listOf(Color(0xFF28223D).copy(alpha = .22f), Color.Transparent), center = Offset(size.width, size.height * .75f), radius = size.width * .7f))
            }
            Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 22.dp)) {
                Row(Modifier.fillMaxWidth().padding(top = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(Brush.linearGradient(listOf(Color(0xFFFF5369), Color(0xFF8C102B)))), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Security, null, tint = Color.White, modifier = Modifier.size(23.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("WiNNER", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                        Text("V P N  /  PRIVATE NETWORK", color = Muted, fontSize = 8.sp, letterSpacing = 1.5.sp)
                    }
                    Box(Modifier.size(42.dp).clip(CircleShape).background(Panel).border(1.dp, Color.White.copy(alpha = .08f), CircleShape), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Settings, null, tint = Color.White, modifier = Modifier.size(19.dp))
                    }
                }
                Spacer(Modifier.height(32.dp))
                Text("YOUR NETWORK,", color = Muted, fontSize = 11.sp, letterSpacing = 2.6.sp, fontWeight = FontWeight.SemiBold)
                Text("REIMAGINED.", color = Color.White, fontSize = 29.sp, letterSpacing = 1.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(10.dp))
                Text("A cleaner, smarter way to connect.", color = Muted, fontSize = 13.sp)
                Spacer(Modifier.height(24.dp))
                Box(Modifier.fillMaxWidth().height(270.dp), contentAlignment = Alignment.Center) {
                    Canvas(Modifier.fillMaxSize()) {
                        val c = Offset(size.width / 2f, size.height / 2f)
                        val r = size.minDimension * .34f
                        drawCircle(Brush.radialGradient(listOf(Red.copy(alpha = .16f * glow), Color.Transparent), c, r * 2.2f), radius = r * 2.2f, center = c)
                        drawCircle(Color(0xFF29202A), r * 1.42f, c, style = androidx.compose.ui.graphics.drawscope.Stroke(1.dp.toPx()))
                        drawCircle(Brush.sweepGradient(listOf(Color.Transparent, Red.copy(alpha = .9f), Color(0xFFFFA0AC), Color.Transparent)), r * 1.25f, c, style = androidx.compose.ui.graphics.drawscope.Stroke(3.dp.toPx()))
                        drawCircle(Color.White.copy(alpha = .10f), r * 1.08f, c, style = androidx.compose.ui.graphics.drawscope.Stroke(1.dp.toPx()))
                    }
                    Box(Modifier.size(164.dp).shadow(28.dp, CircleShape, ambientColor = Red.copy(alpha = .35f), spotColor = Red.copy(alpha = .5f)).clip(CircleShape).background(Brush.linearGradient(listOf(Color(0xFF29212B), Color(0xFF101117), Color(0xFF3B1421)))).border(1.dp, Color(0xFFFF7B8D).copy(alpha = .5f), CircleShape), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Rounded.Bolt, null, tint = Red, modifier = Modifier.size(36.dp))
                            Spacer(Modifier.height(5.dp))
                            Text("WiNNER", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                            Text("CORE", color = Red, fontSize = 9.sp, letterSpacing = 3.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(7.dp).clip(CircleShape).background(if (attempted) Color(0xFFFFC45B) else Muted))
                    Spacer(Modifier.width(8.dp))
                    Text(if (attempted) "ENGINE SETUP REQUIRED" else "READY WHEN YOU ARE", color = if (attempted) Color(0xFFFFC45B) else Muted, fontSize = 10.sp, letterSpacing = 1.7.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(25.dp))
                Text("CONNECTION MODE", color = Muted, fontSize = 9.sp, letterSpacing = 1.8.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("SMART CONNECT", "COUNTRY SELECT", "MULTI-LOCATION").forEach { mode ->
                        val active = selectedMode == mode
                        Box(Modifier.weight(1f).clip(RoundedCornerShape(13.dp)).background(if (active) Color(0xFF351722) else Panel).border(1.dp, if (active) Red.copy(alpha = .65f) else Color.White.copy(alpha = .06f), RoundedCornerShape(13.dp)).clickable { selectedMode = mode }.padding(vertical = 13.dp, horizontal = 4.dp), contentAlignment = Alignment.Center) {
                            Text(mode, color = if (active) Color.White else Muted, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = .3.sp)
                        }
                    }
                }
                Spacer(Modifier.height(17.dp))
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Panel).border(1.dp, Color.White.copy(alpha = .07f), RoundedCornerShape(16.dp)).clickable { selectedCountry = if (selectedCountry.startsWith("Auto")) "Netherlands • Amsterdam" else "Auto • Best route" }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Public, null, tint = Red, modifier = Modifier.size(21.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("SERVER LOCATION", color = Muted, fontSize = 8.sp, letterSpacing = 1.5.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(selectedCountry, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Icon(Icons.Rounded.KeyboardArrowDown, null, tint = Muted)
                }
                Spacer(Modifier.weight(1f))
                Box(Modifier.fillMaxWidth().height(58.dp).shadow(18.dp, RoundedCornerShape(18.dp), spotColor = Red.copy(alpha = .28f)).clip(RoundedCornerShape(18.dp)).background(Brush.horizontalGradient(listOf(Color(0xFFFF405C), Color(0xFFB91437)))).clickable { attempted = true }, contentAlignment = Alignment.Center) {
                    Text(if (attempted) "ENGINE NOT CONFIGURED   ›" else "CONNECT TO WiNNER   ›", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.1.sp)
                }
                Spacer(Modifier.height(12.dp))
                Text("TRANSPORT ENGINE INTEGRATION PENDING", Modifier.fillMaxWidth(), color = Color(0xFF656A78), fontSize = 8.sp, letterSpacing = .8.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}
