package dev.yashksp.riff.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.width

/** Temporary UI preview; values stay in Compose state and are not saved. */
@Composable
internal fun SquishSwitchSettingsPreview() {
    var highQuality by remember { mutableStateOf(false) }
    var normalizeVolume by remember { mutableStateOf(false) }
    var cellularDownloads by remember { mutableStateOf(false) }
    var airplaneMode by remember { mutableStateOf(false) }
    var playbackNotifications by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 16.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF181818))
            .padding(vertical = 8.dp),
    ) {
        Text(
            text = "Switch preview",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
        )

        SwitchPreviewGroup(title = "Playback") {
            SwitchPreviewRow("High Quality Audio", highQuality) { highQuality = it }
            SwitchPreviewDivider()
            SwitchPreviewRow("Normalize Volume", normalizeVolume) { normalizeVolume = it }
        }
        SwitchPreviewGroup(title = "Network") {
            SwitchPreviewRow("Download over Cellular", cellularDownloads) { cellularDownloads = it }
            SwitchPreviewDivider()
            SwitchPreviewRow("Airplane Mode", airplaneMode) { airplaneMode = it }
        }
        SwitchPreviewGroup(title = "Notifications") {
            SwitchPreviewRow("Playback notifications", playbackNotifications) { playbackNotifications = it }
        }
        Text(
            text = "Preview only. These switches do not change playback or network settings.",
            color = Color(0xFFB3B3B3),
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
        )
    }
}

@Composable
private fun SwitchPreviewGroup(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = title,
            color = Color(0xFFB3B3B3),
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 4.dp),
        )
        content()
    }
}

@Composable
private fun SwitchPreviewRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(8.dp))
        SquishSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}

@Composable
private fun SwitchPreviewDivider() {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(start = 18.dp, end = 18.dp)
            .height(1.dp)
            .background(Color.White.copy(alpha = 0.08f)),
    )
}
