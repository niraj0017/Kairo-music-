/** Kairo Music Project (C) 2026 Licensed under GPL-3.0 | See git history for contributors */
package echo.music.iad1tya.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import echo.music.iad1tya.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityHistoryBottomSheet(
  onDismiss: () -> Unit,
  totalPlayTimeMs: Long,
  allTimePlayTimeMs: Long,
  uniqueSongs: Int,
  uniqueArtists: Int,
  uniqueAlbums: Int,
  periodLabel: String,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    dragHandle = { BottomSheetDefaults.DragHandle() },
    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .padding(horizontal = 24.dp)
          .padding(bottom = 32.dp)
          .animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      ActivityHistoryHeader(onDismiss, periodLabel)
      Spacer(modifier = Modifier.height(24.dp))
      TotalListeningTimeCard(totalPlayTimeMs)
      Spacer(modifier = Modifier.height(16.dp))
      UniqueMetricsRow(uniqueSongs, uniqueArtists, uniqueAlbums)
      Spacer(modifier = Modifier.height(16.dp))
      AllTimePlayTimeCard(allTimePlayTimeMs)
    }
  }
}

@Composable
private fun ActivityHistoryHeader(onDismiss: () -> Unit, periodLabel: String) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = stringResource(R.string.activity_history),
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = periodLabel,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    Spacer(modifier = Modifier.width(8.dp))
    IconButton(onClick = onDismiss) {
      Icon(
        painter = painterResource(R.drawable.close),
        contentDescription = stringResource(R.string.close),
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun TotalListeningTimeCard(totalPlayTimeMs: Long) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(24.dp),
    color = MaterialTheme.colorScheme.surfaceContainerHigh,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      val durationText = formatDuration(totalPlayTimeMs)
      val durationFontSize =
        when {
          durationText.length <= 7 -> 36.sp
          durationText.length == 8 -> 30.sp
          durationText.length == 9 -> 26.sp
          else -> 22.sp
        }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = stringResource(R.string.total_listening_time),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = durationText,
          style =
            MaterialTheme.typography.headlineLarge.copy(
              fontWeight = FontWeight.Bold,
              fontSize = durationFontSize,
              letterSpacing = (-1).sp,
            ),
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Spacer(modifier = Modifier.width(16.dp))
      Box(
        modifier = Modifier.size(48.dp).background(MaterialTheme.colorScheme.surface, CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          painter = painterResource(R.drawable.timer),
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(24.dp),
        )
      }
    }
  }
}

@Composable
private fun UniqueMetricsRow(uniqueSongs: Int, uniqueArtists: Int, uniqueAlbums: Int) {
  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
    UniqueMetricSegment(
      modifier = Modifier.weight(1f),
      value = uniqueSongs,
      labelResource = R.string.songs,
      iconResource = R.drawable.music_note,
      start = true,
    )
    Spacer(modifier = Modifier.width(3.dp))
    UniqueMetricSegment(
      modifier = Modifier.weight(1f),
      value = uniqueArtists,
      labelResource = R.string.artists,
      iconResource = R.drawable.artist,
    )
    Spacer(modifier = Modifier.width(3.dp))
    UniqueMetricSegment(
      modifier = Modifier.weight(1f),
      value = uniqueAlbums,
      labelResource = R.string.albums,
      iconResource = R.drawable.album,
      end = true,
    )
  }
}

@Composable
private fun UniqueMetricSegment(
  modifier: Modifier,
  value: Int,
  labelResource: Int,
  iconResource: Int,
  start: Boolean = false,
  end: Boolean = false,
) {
  val valueText = value.toString()
  val valueFontSize =
    when {
      valueText.length <= 3 -> 26.sp
      valueText.length == 4 -> 21.sp
      else -> 17.sp
    }
  Box(
    modifier =
      modifier.height(112.dp)
        .background(
          color = MaterialTheme.colorScheme.surfaceContainerHigh,
          shape =
            RoundedCornerShape(
              topStart = if (start) 20.dp else 6.dp,
              bottomStart = if (start) 20.dp else 6.dp,
              topEnd = if (end) 20.dp else 6.dp,
              bottomEnd = if (end) 20.dp else 6.dp,
            ),
        ),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.padding(horizontal = 4.dp),
    ) {
      Icon(
        painter = painterResource(iconResource),
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(20.dp),
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = valueText,
        style =
          MaterialTheme.typography.titleLarge.copy(
            fontWeight = FontWeight.Bold,
            fontSize = valueFontSize,
            letterSpacing = (-0.5).sp,
          ),
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = stringResource(labelResource),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontWeight = FontWeight.Medium,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun AllTimePlayTimeCard(allTimePlayTimeMs: Long) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(24.dp),
    color = MaterialTheme.colorScheme.surfaceContainerHigh,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.weight(1f),
      ) {
        Box(
          modifier = Modifier.size(40.dp).background(MaterialTheme.colorScheme.surface, CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            painter = painterResource(R.drawable.timer),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
          )
        }
        Column {
          Text(
            text = stringResource(R.string.all_time),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = stringResource(R.string.total_listening_time),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
      Spacer(modifier = Modifier.width(16.dp))
      val allTimeText = formatDuration(allTimePlayTimeMs)
      val allTimeFontSize =
        when {
          allTimeText.length <= 7 -> 22.sp
          allTimeText.length == 8 -> 20.sp
          allTimeText.length == 9 -> 18.sp
          else -> 16.sp
        }
      Text(
        text = allTimeText,
        style =
          MaterialTheme.typography.titleLarge.copy(
            fontWeight = FontWeight.Bold,
            fontSize = allTimeFontSize,
            letterSpacing = (-0.5).sp,
          ),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

/** Converts milliseconds to a human-readable "Xh Ym" string */
private fun formatDuration(ms: Long): String {
  if (ms <= 0L) return "0m"
  val totalMinutes = ms / 60_000
  val hours = totalMinutes / 60
  val minutes = totalMinutes % 60
  return when {
    hours > 0 && minutes > 0 -> "${hours}h ${minutes}m"
    hours > 0 -> "${hours}h"
    else -> "${minutes}m"
  }
}
