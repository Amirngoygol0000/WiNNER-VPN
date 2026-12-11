package com.winner.vpn

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
private val Panel2 = Color(0xFF191B25)
private val Red = Color(0xFFFF304F)
private val Muted = Color(0xFF858A9B)
private val White = Color(0xFFF7F7FA)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { WinnerApp() } }
    }
}

private enum class Page { HOME, LOCATIONS, ACTIVITY, SETTINGS }

@Composable
private fun WinnerApp() {
    var page by remember { mutableStateOf(Page.HOME) }
    var mode by remember { mutableStateOf("SMART CONNECT") }
    var country by remember { mutableStateOf("Auto • Best route") }
    var autoConnect by remember { mutableStateOf(true) }
    var killSwitch by remember { mutableStateOf(false) }
    var attempted by remember { mutableStateOf(false) }

    Surface(Modifier.fillMaxSize(), color = Night) {
        Box(Modifier.fillMaxSize()) {
            AmbientBackground()
            Column(Modifier.fillMaxSize().statusBarsPadding()) {
                Header()
                Box(Modifier.weight(1f)) {
                    when (page) {
                        Page.HOME -> HomePage(mode, { mode = it }, country, { country = it }, attempted, { attempted = true })
                        Page.LOCATIONS -> LocationsPage(country) { country = it; page = Page.HOME }
                        Page.ACTIVITY -> ActivityPage()
                        Page.SETTINGS -> SettingsPage(autoConnect, { autoConnect = it }, killSwitch, { killSwitch = it })
                    }
                }
                BottomNavigation(page) { page = it }
            }
        }
    }
}

@Composable
private fun AmbientBackground() {
    val transition = rememberInfiniteTransition(label = "ambient")
    val drift by transition.animateFloat(0.82f, 1.08f, infiniteRepeatable(tween(4200, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "drift")
    Canvas(Modifier.fillMaxSize()) {
        drawRect(Brush.verticalGradient(listOf(Color(0xFF0B0B12), Night, Color(0xFF090A10))))
        drawCircle(Brush.radialGradient(listOf(Red.copy(alpha = .14f * drift), Color.Transparent), Offset(size.width * .82f, size.height * .18f), size.width * .72f), size.width * .72f, Offset(size.width * .82f, size.height * .18f))
        drawCircle(Brush.radialGradient(listOf(Color(0xFF52223A).copy(alpha = .13f), Color.Transparent), Offset(size.width * .04f, size.height * .72f), size.width * .62f), size.width * .62f, Offset(size.width * .04f, size.height * .72f))
        val grid = Color.White.copy(alpha = .018f)
        for (i in 0..12) {
            val x = size.width * i / 12f
            drawLine(grid, Offset(x, 0f), Offset(x, size.height), 1f)
        }
    }
}

@Composable
private fun Header() {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(43.dp).shadow(14.dp, RoundedCornerShape(14.dp), spotColor = Red.copy(alpha = .38f))
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.linearGradient(listOf(Color(0xFFFF667A), Color(0xFF8C102B)))),
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Rounded.Security, null, tint = White, modifier = Modifier.size(24.dp)) }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("WiNNER", color = White, fontSize = 20.sp, fontWeight = FontWeight.Black, letterSpacing = 2.2.sp)
            Text("PRIVATE NETWORK", color = Muted, fontSize = 8.sp, letterSpacing = 2.1.sp)
        }
        Row(
            Modifier.clip(CircleShape).background(Color(0xFF171A20)).border(1.dp, Color.White.copy(alpha = .07f), CircleShape).padding(horizontal = 11.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(6.dp).clip(CircleShape).background(Color(0xFFFFC45B)))
            Spacer(Modifier.width(7.dp))
            Text("OFFLINE", color = Color(0xFFFFC45B), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        }
    }
}

@Composable
private fun HomePage(mode: String, onMode: (String) -> Unit, country: String, onCountry: (String) -> Unit, attempted: Boolean, onConnect: () -> Unit) {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 22.dp, end = 22.dp, top = 8.dp, bottom = 22.dp),
        verticalArrangement = Arrangement.spacedBy(17.dp)
    ) {
        item {
            Column {
                Text("YOUR NETWORK,", color = Muted, fontSize = 10.sp, letterSpacing = 3.sp, fontWeight = FontWeight.SemiBold)
                Text("WITHOUT LIMITS.", color = White, fontSize = 27.sp, letterSpacing = .4.sp, fontWeight = FontWeight.ExtraBold)
                Text("A smarter way to move through the internet.", color = Muted, fontSize = 12.sp)
            }
        }
        item { CoreOrb(attempted) }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(7.dp).clip(CircleShape).background(if (attempted) Color(0xFFFFC45B) else Muted))
                Spacer(Modifier.width(8.dp))
                Text(if (attempted) "VPN ENGINE NOT CONFIGURED" else "READY WHEN YOU ARE", color = if (attempted) Color(0xFFFFC45B) else Muted, fontSize = 9.sp, letterSpacing = 1.7.sp, fontWeight = FontWeight.Bold)
            }
        }
        item {
            SectionLabel("CONNECTION MODE", "CHOOSE YOUR ROUTE")
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("SMART CONNECT", "COUNTRY SELECT", "MULTI-LOCATION").forEach { value ->
                    val active = mode == value
                    Box(
                        Modifier.weight(1f).clip(RoundedCornerShape(13.dp))
                            .background(if (active) Color(0xFF351722) else Panel)
                            .border(1.dp, if (active) Red.copy(alpha = .65f) else Color.White.copy(alpha = .06f), RoundedCornerShape(13.dp))
                            .clickable { onMode(value) }.padding(vertical = 14.dp, horizontal = 3.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(value, color = if (active) White else Muted, fontSize = 7.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, letterSpacing = .2.sp)
                    }
                }
            }
        }
        item {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(Brush.linearGradient(listOf(Panel2, Panel)))
                    .border(1.dp, Color.White.copy(alpha = .07f), RoundedCornerShape(17.dp))
                    .clickable { onCountry(if (country.startsWith("Auto")) "Germany • Frankfurt" else "Auto • Best route") }
                    .padding(15.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(42.dp).clip(RoundedCornerShape(13.dp)).background(Color(0xFF351722)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Public, null, tint = Red, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("SELECTED LOCATION", color = Muted, fontSize = 8.sp, letterSpacing = 1.4.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(country, color = White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
                Icon(Icons.Rounded.ExpandMore, null, tint = Muted)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard("LATENCY", "— ms", "Awaiting test", Modifier.weight(1f))
                MetricCard("NETWORK", "Offline", "Not connected", Modifier.weight(1f))
            }
        }
        item {
            Box(
                Modifier.fillMaxWidth().height(58.dp).shadow(18.dp, RoundedCornerShape(18.dp), spotColor = Red.copy(alpha = .35f))
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0xFFFF5369), Color(0xFFB91437))))
                    .clickable { onConnect() },
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Bolt, null, tint = White, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(9.dp))
                    Text(if (attempted) "ENGINE SETUP REQUIRED" else "CONNECT TO WiNNER", color = White, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.2.sp)
                }
            }
            Text("CONNECTION WILL BE ENABLED AFTER VPN ENGINE INTEGRATION", Modifier.fillMaxWidth().padding(top = 9.dp), color = Color(0xFF626775), fontSize = 7.sp, letterSpacing = .55.sp, textAlign = TextAlign.Center)

            Text("TG : @WiNNER_ONTOP", Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 8.dp), color = Red, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp, textAlign = TextAlign.Center)        }
    }
}

@Composable
private fun CoreOrb(attempted: Boolean) {
    val transition = rememberInfiniteTransition(label = "orb")
    val rotation by transition.animateFloat(0f, 360f, infiniteRepeatable(tween(15000, easing = FastOutSlowInEasing)), label = "rotation")
    val pulse by transition.animateFloat(.82f, 1.08f, infiniteRepeatable(tween(1900), RepeatMode.Reverse), label = "pulse")
    Box(Modifier.fillMaxWidth().height(248.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = size.minDimension * .30f
            drawCircle(Brush.radialGradient(listOf(Red.copy(alpha = .20f * pulse), Color.Transparent), center, radius * 2.3f), radius * 2.3f, center)
            drawCircle(Color(0xFF30202A), radius * 1.56f, center, style = androidx.compose.ui.graphics.drawscope.Stroke(1.dp.toPx()))
            drawArc(Brush.sweepGradient(listOf(Color.Transparent, Red, Color(0xFFFFA1AE), Color.Transparent)), rotation, 205f, false, topLeft = Offset(center.x - radius * 1.36f, center.y - radius * 1.36f), size = androidx.compose.ui.geometry.Size(radius * 2.72f, radius * 2.72f), style = androidx.compose.ui.graphics.drawscope.Stroke(3.dp.toPx(), cap = StrokeCap.Round))
            drawArc(Color.White.copy(alpha = .12f), 195f, 145f, false, topLeft = Offset(center.x - radius * 1.20f, center.y - radius * 1.20f), size = androidx.compose.ui.geometry.Size(radius * 2.4f, radius * 2.4f), style = androidx.compose.ui.graphics.drawscope.Stroke(1.dp.toPx()))
            drawCircle(Red.copy(alpha = .8f), 3.dp.toPx(), Offset(center.x + radius * 1.36f, center.y - radius * .15f))
            drawCircle(Color(0xFFFFA1AE), 2.dp.toPx(), Offset(center.x - radius * 1.1f, center.y + radius * .78f))
        }
        Box(
            Modifier.size(154.dp).shadow(28.dp, CircleShape, ambientColor = Red.copy(alpha = .32f), spotColor = Red.copy(alpha = .48f))
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(Color(0xFF3B202D), Color(0xFF11121A), Color(0xFF321421))))
                .border(1.dp, Color(0xFFFF8B9B).copy(alpha = .58f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Canvas(Modifier.fillMaxSize()) {
                drawCircle(Color.White.copy(alpha = .035f), size.minDimension * .42f, Offset(size.width * .42f, size.height * .34f))
                drawCircle(Color.Black.copy(alpha = .22f), size.minDimension * .47f, Offset(size.width * .64f, size.height * .70f))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Rounded.Bolt, null, tint = Red, modifier = Modifier.size(34.dp))
                Text("WiNNER", color = White, fontSize = 18.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                Text("CORE", color = Red, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
            }
        }
        Text("01", Modifier.align(Alignment.TopStart).padding(start = 28.dp, top = 36.dp), color = Red.copy(alpha = .75f), fontSize = 9.sp, letterSpacing = 2.sp)
        Text("SECURE ROUTING", Modifier.align(Alignment.BottomEnd).padding(end = 22.dp, bottom = 34.dp), color = Muted, fontSize = 7.sp, letterSpacing = 1.5.sp)
    }
}

@Composable
private fun LocationsPage(selected: String, onSelect: (String) -> Unit) {
    val locations = listOf(
        Triple("Germany", "Frankfurt", "DE"),
        Triple("Netherlands", "Amsterdam", "NL"),
        Triple("United States", "New York", "US"),
        Triple("United Kingdom", "London", "UK"),
        Triple("France", "Paris", "FR"),
        Triple("Auto Select", "Best available route", "AUTO")
    )
    Column(Modifier.fillMaxSize().padding(horizontal = 22.dp)) {
        Spacer(Modifier.height(12.dp))
        Text("WiNNER COUNTRY SELECT", color = White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        Text("Choose a location from the available server pool.", color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(20.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
            items(locations) { item ->
                val label = if (item.third == "AUTO") "Auto • Best route" else "${item.first} • ${item.second}"
                val active = selected == label
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                        .background(if (active) Color(0xFF28151E) else Panel)
                        .border(1.dp, if (active) Red.copy(alpha = .55f) else Color.White.copy(alpha = .06f), RoundedCornerShape(16.dp))
                        .clickable { onSelect(label) }.padding(15.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFF24202A)), contentAlignment = Alignment.Center) {
                        Text(item.third, color = if (active) Red else White, fontSize = 10.sp, fontWeight = FontWeight.Black)
                    }
                    Spacer(Modifier.width(13.dp))
                    Column(Modifier.weight(1f)) {
                        Text(item.first, color = White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text(item.second, color = Muted, fontSize = 10.sp)
                    }
                    if (active) Icon(Icons.Rounded.CheckCircle, null, tint = Red, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
private fun ActivityPage() {
    Column(Modifier.fillMaxSize().padding(22.dp)) {
        Text("CONNECTION HISTORY", color = White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        Text("Your recent WiNNER activity will appear here.", color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(20.dp))
        EmptyState("No connection sessions yet", "Once the VPN engine is connected, session details and diagnostics will be recorded here.")
    }
}

@Composable
private fun SettingsPage(autoConnect: Boolean, onAuto: (Boolean) -> Unit, killSwitch: Boolean, onKill: (Boolean) -> Unit) {
    Column(Modifier.fillMaxSize().padding(22.dp)) {
        Text("PREFERENCES", color = White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        Text("Tune your WiNNER experience.", color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(20.dp))
        SettingRow("Auto connect", "Connect automatically when a trusted network is unavailable.", autoConnect, onAuto)
        Spacer(Modifier.height(10.dp))
        SettingRow("Network lock", "Block traffic outside the VPN when supported by the engine.", killSwitch, onKill)
        Spacer(Modifier.height(18.dp))
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Panel).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Security, null, tint = Red, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(12.dp))
            Column {
                Text("WiNNER SECURITY", color = White, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Text("No panel credentials are stored in the app UI.", color = Muted, fontSize = 10.sp)
            }
        }
        Spacer(Modifier.height(18.dp))
        Text("VERSION 1.0.0 • ENGINE INTEGRATION IN PROGRESS", color = Color(0xFF646978), fontSize = 8.sp, letterSpacing = .8.sp)
    }
}

@Composable
private fun SettingRow(title: String, description: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Panel).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, color = White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Text(description, color = Muted, fontSize = 10.sp, lineHeight = 14.sp)
        }
        Switch(checked = checked, onCheckedChange = onChecked, colors = SwitchDefaults.colors(checkedThumbColor = White, checkedTrackColor = Red, uncheckedThumbColor = Muted, uncheckedTrackColor = Panel2))
    }
}

@Composable
private fun EmptyState(title: String, detail: String) {
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Panel).border(1.dp, Color.White.copy(alpha = .06f), RoundedCornerShape(18.dp)).padding(24.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Rounded.Timeline, null, tint = Red, modifier = Modifier.size(32.dp))
            Spacer(Modifier.height(12.dp))
            Text(title, color = White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            Text(detail, color = Muted, fontSize = 10.sp, textAlign = TextAlign.Center, lineHeight = 15.sp)
        }
    }
}

@Composable
private fun MetricCard(title: String, value: String, caption: String, modifier: Modifier = Modifier) {
    Column(modifier.clip(RoundedCornerShape(15.dp)).background(Panel).border(1.dp, Color.White.copy(alpha = .06f), RoundedCornerShape(15.dp)).padding(13.dp)) {
        Text(title, color = Muted, fontSize = 8.sp, letterSpacing = 1.2.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(7.dp))
        Text(value, color = White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Text(caption, color = Muted, fontSize = 9.sp)
    }
}

@Composable
private fun SectionLabel(title: String, subtitle: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, color = White, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        Spacer(Modifier.weight(1f))
        Text(subtitle, color = Muted, fontSize = 7.sp, letterSpacing = .6.sp)
    }
}

@Composable
private fun BottomNavigation(selected: Page, onSelect: (Page) -> Unit) {
    Row(
        Modifier.fillMaxWidth().navigationBarsPadding().background(Color(0xF20D0E14))
            .border(BorderStroke(1.dp, Color.White.copy(alpha = .06f)))
            .padding(horizontal = 10.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        NavItem("HOME", Icons.Rounded.Home, selected == Page.HOME) { onSelect(Page.HOME) }
        NavItem("LOCATIONS", Icons.Rounded.Public, selected == Page.LOCATIONS) { onSelect(Page.LOCATIONS) }
        NavItem("ACTIVITY", Icons.Rounded.Timeline, selected == Page.ACTIVITY) { onSelect(Page.ACTIVITY) }
        NavItem("SETTINGS", Icons.Rounded.Settings, selected == Page.SETTINGS) { onSelect(Page.SETTINGS) }
    }
}

@Composable
private fun NavItem(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, active: Boolean, onClick: () -> Unit) {
    Column(Modifier.clip(RoundedCornerShape(12.dp)).clickable { onClick() }.padding(horizontal = 10.dp, vertical = 5.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, null, tint = if (active) Red else Muted, modifier = Modifier.size(20.dp))
        Spacer(Modifier.height(4.dp))
        Text(label, color = if (active) White else Muted, fontSize = 7.sp, letterSpacing = .7.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium)
    }
}
