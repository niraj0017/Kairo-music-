package echo.music.iad1tya.ui.component

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import echo.music.iad1tya.KairoUpdate
import echo.music.iad1tya.R

@Composable
fun KairoUpdateDialog(update: KairoUpdate, onDismiss: () -> Unit) {
  val context = LocalContext.current

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(stringResource(R.string.kairo_update_available_title, update.versionName)) },
    text = {
      Text(
        text =
          update.changelog.ifBlank {
            stringResource(R.string.update_available_message)
          },
        style = MaterialTheme.typography.bodyMedium,
      )
    },
    confirmButton = {
      TextButton(
        onClick = {
          try {
            context.startActivity(
              Intent(Intent.ACTION_VIEW, Uri.parse(update.downloadPageUrl)),
            )
            onDismiss()
          } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, R.string.browser_unavailable, Toast.LENGTH_SHORT).show()
          }
        },
      ) {
        Text(stringResource(R.string.update_now))
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text(stringResource(R.string.not_now))
      }
    },
  )
}
