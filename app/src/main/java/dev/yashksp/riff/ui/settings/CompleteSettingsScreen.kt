package dev.yashksp.riff.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CompleteSettingsScreen(jellyAnimationsEnabled: Boolean, onJellyAnimationsChange: (Boolean) -> Unit, onBack: () -> Unit, onOpenAdvancedSettings: (String?) -> Unit, onOpenImporter: () -> Unit) {
    var selectedCategory by remember { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to Color(0xFF2B5A9F), 0.4f to Color(0xFF0F0F0F), 1f to Color.Black)).safeDrawingPadding()) {
        Box(Modifier.fillMaxWidth().height(64.dp), contentAlignment = Alignment.Center) {
            IconButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterStart)) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White) }
            Text("Settings", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
        LazyColumn(contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 30.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Color.White.copy(alpha = .08f)).clickable { onOpenAdvancedSettings("Profile") }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(70.dp).clip(CircleShape).background(Color.White.copy(alpha = .2f)), contentAlignment = Alignment.Center) { Icon(Icons.Default.Person, null, tint = Color.White, modifier = Modifier.size(40.dp)) }
                    Spacer(Modifier.width(16.dp))
                    Column { Text("Profile", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold); Text("View and edit your details", color = Color.White.copy(alpha = .7f)) }
                }
                Spacer(Modifier.height(18.dp))
            }
            item { JellyChipRow(listOf("All", "App", "About"), selectedCategory) { selectedCategory = it } }
            if (selectedCategory != 2) item { SettingsItem(Icons.Default.MusicNote, "Import from Spotify", "Open Library to import a Spotify playlist") { onOpenImporter() } }
            if (selectedCategory != 2) item { SettingsItem(Icons.Default.Download, "Downloads", "View and manage offline songs") { onOpenAdvancedSettings("Downloads") } }
            if (selectedCategory != 2) item { SettingsItem(Icons.Default.Settings, "Audio Quality", "Adjust streaming and download quality") { onOpenAdvancedSettings("Playback") } }
            if (selectedCategory != 1) item { SettingsItem(Icons.Default.Info, "About Spotter", "App information and support") { onOpenAdvancedSettings("About") } }
            item { SettingsItem(Icons.Default.Settings, "All settings", "Open playback, appearance and profile options") { onOpenAdvancedSettings(null) } }
            item {
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color.Black.copy(alpha = .3f)).padding(horizontal = 20.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Jelly animations", color = Color.White, modifier = Modifier.weight(1f)); SquishSwitch(checked = jellyAnimationsEnabled, onCheckedChange = onJellyAnimationsChange)
                }
            }
            item { Text("MADE BY YASH", modifier = Modifier.fillMaxWidth().padding(top = 28.dp), color = Color.White.copy(alpha = .6f), letterSpacing = 3.sp, fontSize = 12.sp, textAlign = TextAlign.Center) }
        }
    }
}

@Composable
private fun SettingsItem(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color.Black.copy(alpha = .3f)).clickable(onClick = onClick).padding(horizontal = 20.dp, vertical = 18.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Color.White.copy(alpha = .7f)); Spacer(Modifier.width(16.dp)); Column(Modifier.weight(1f)) { Text(title, color = Color.White, fontSize = 16.sp); Text(subtitle, color = Color.White.copy(alpha = .7f), fontSize = 13.sp) }; Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Color.White.copy(alpha = .5f))
    }
}
