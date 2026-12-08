package dev.lelonio.square.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.snap
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.adamglin.PhosphorIcons
import com.adamglin.phosphoricons.Regular
import com.adamglin.phosphoricons.regular.*
import androidx.compose.material3.MaterialTheme
import dev.lelonio.square.data.ListeningEvent
import dev.lelonio.square.ui.theme.Ink
import dev.lelonio.square.ui.theme.InkDim
import dev.lelonio.square.ui.theme.spotterMotionEnabled
import dev.lelonio.square.ui.theme.spotterMotionDuration

@Composable
fun SpotterSidePanel(
    name: String,
    email: String,
    avatarUrl: String?,
    events: List<ListeningEvent>,
    onDismiss: () -> Unit,
    onAddAccount: () -> Unit,
    onOpenRecents: () -> Unit,
    onOpenUpdates: () -> Unit,
    onOpenSettings: () -> Unit,
    onSignOut: () -> Unit,
) {
    var showingStats by rememberSaveable { mutableStateOf(false) }
    var panelEntered by remember { mutableStateOf(false) }
    val systemMotionEnabled = remember { spotterMotionEnabled() }
    val panelProgress by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (panelEntered) 1f else 0f,
        animationSpec = if (systemMotionEnabled) spring(dampingRatio = 0.82f, stiffness = 360f) else snap(),
        label = "accountPanelEnter",
    )
    LaunchedEffect(Unit) { panelEntered = true }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Row(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.58f))) {
            Column(
                Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(0.88f)
                    .widthIn(max = 390.dp)
                    .graphicsLayer {
                        translationX = (1f - panelProgress) * size.width * -0.22f
                        alpha = panelProgress
                        scaleX = 0.985f + panelProgress * 0.015f
                    }
                    .background(MaterialTheme.colorScheme.background)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(start = 14.dp, end = 14.dp, top = 18.dp, bottom = 18.dp),
            ) {
                AnimatedContent(
                    modifier = Modifier.weight(1f),
                    targetState = showingStats,
                    transitionSpec = {
                        (fadeIn(tween(spotterMotionDuration(180))) + slideInHorizontally(tween(spotterMotionDuration(220))) { if (targetState) it / 4 else -it / 4 }) togetherWith
                            (fadeOut(tween(spotterMotionDuration(140))) + slideOutHorizontally(tween(spotterMotionDuration(180))) { if (targetState) -it / 5 else it / 5 })
                    },
                    label = "sidePanelPage",
                ) { statsVisible ->
                if (statsVisible) {
                    Column(Modifier.fillMaxSize()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SidePanelAction("Back", PhosphorIcons.Regular.ArrowLeft, onClick = {
                            showingStats = false
                        })
                    }
                    Text(
                        "Listening stats",
                        style = androidx.compose.material3.MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 12.dp, top = 12.dp, bottom = 6.dp),
                    )
                    ListeningStatsContent(events, Modifier.weight(1f))
                    }
                } else {
                    Column(Modifier.fillMaxSize()) {
                    Surface(
                        Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(22.dp),
                    ) {
                        Column {
                            Row(
                                Modifier.fillMaxWidth().clickable(onClick = onOpenSettings).padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                ProfilePicture(
                                    url = avatarUrl,
                                    name = name,
                                    size = 56.dp,
                                    modifier = Modifier.size(56.dp).clip(CircleShape),
                                    decodeSize = 56.dp,
                                )
                                Column(Modifier.weight(1f).padding(start = 14.dp)) {
                                    Text(name, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(email, color = InkDim, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Icon(PhosphorIcons.Regular.CaretRight, contentDescription = null, tint = InkDim)
                            }
                    SidePanelAction("Account settings", PhosphorIcons.Regular.UserCircle, onAddAccount)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    SidePanelAction("Listening stats", PhosphorIcons.Regular.ChartLineUp, onClick = {
                        showingStats = true
                    })
                    SidePanelAction("Recents", PhosphorIcons.Regular.ClockCounterClockwise, onOpenRecents)
                    SidePanelAction("Your updates", PhosphorIcons.Regular.Package, onOpenUpdates)
                    SidePanelAction("Settings and privacy", PhosphorIcons.Regular.GearSix, onOpenSettings)
                    Spacer(Modifier.weight(1f))
                    if (email.isNotBlank()) {
                        Button(
                            onClick = onSignOut,
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .widthIn(min = 140.dp, max = 220.dp)
                                .height(52.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF151515)),
                        ) {
                            Text("Log out", fontWeight = FontWeight.SemiBold)
                        }
                    }
                    }
                }
                }
            }
            Spacer(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable(onClick = onDismiss)
                    .semantics { contentDescription = "Dismiss account menu" },
            )
        }
    }
}

@Composable
private fun SidePanelAction(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    destructive: Boolean = false,
) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Icon(icon, contentDescription = null, tint = if (destructive) Color(0xFFFF7777) else Ink, modifier = Modifier.size(24.dp))
        Text(label, color = if (destructive) Color(0xFFFF7777) else Ink, style = androidx.compose.material3.MaterialTheme.typography.titleMedium)
    }
}

@Composable
fun ListeningStatsContent(events: List<ListeningEvent>, modifier: Modifier = Modifier) {
    val currentMonth = remember { java.time.YearMonth.now() }
    val months = remember(events) {
        val zone = java.time.ZoneId.systemDefault()
        (events.map { event ->
            java.time.YearMonth.from(java.time.Instant.ofEpochMilli(event.startedAt).atZone(zone))
        } + currentMonth).distinct().sortedDescending().take(12)
    }
    var selectedMonthKey by rememberSaveable { mutableStateOf(currentMonth.toString()) }
    val selectedMonth = months.firstOrNull { it.toString() == selectedMonthKey } ?: months.first()

    Column(
        modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            months.forEach { month ->
                val selected = month == selectedMonth
                Surface(
                    modifier = Modifier.selectable(
                        selected = selected,
                        role = Role.RadioButton,
                        onClick = { selectedMonthKey = month.toString() },
                    ),
                    shape = RoundedCornerShape(24.dp),
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                ) {
                    Text(
                        month.month.name.lowercase().replaceFirstChar(Char::uppercase) + " '" + month.year.toString().takeLast(2),
                        color = if (selected) MaterialTheme.colorScheme.onPrimary else Ink,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    )
                }
            }
        }
        AnimatedContent(
            targetState = selectedMonth,
            transitionSpec = {
                (fadeIn(tween(spotterMotionDuration(180))) + slideInHorizontally(tween(spotterMotionDuration(220))) { it / 8 }) togetherWith
                    (fadeOut(tween(spotterMotionDuration(120))) + slideOutHorizontally(tween(spotterMotionDuration(180))) { -it / 12 })
            },
            label = "listeningMonth",
        ) { month ->
            val summary = remember(events, month) { dev.lelonio.square.data.ListeningHistory.summarize(events, month) }
            val hours = summary.minutes / 60
            val minutes = summary.minutes % 60
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(month.month.name.lowercase().replaceFirstChar(Char::uppercase) + " ${month.year}", color = InkDim)
                        Text("${hours}h ${minutes}m", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        Text("${summary.plays} songs listened to", color = InkDim)
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Top songs", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    if (summary.tracks.isEmpty()) Text("Your measured listening history for this month will appear here.", color = InkDim)
                    summary.tracks.take(5).forEachIndexed { index, (track, count) ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("${index + 1}", color = InkDim, modifier = Modifier.width(24.dp))
                            Text(track.name, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("$count", color = InkDim)
                        }
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Top artists", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    if (summary.artists.isEmpty()) Text("Artist totals are based on songs you actually listened to.", color = InkDim)
                    summary.artists.take(5).forEachIndexed { index, (artist, count) ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("${index + 1}", color = InkDim, modifier = Modifier.width(24.dp))
                            Text(artist, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("$count", color = InkDim)
                        }
                    }
                }
            }
        }
    }
}
