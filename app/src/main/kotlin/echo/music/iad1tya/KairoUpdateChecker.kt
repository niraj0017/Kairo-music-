package echo.music.iad1tya

import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

data class KairoUpdate(
  val versionCode: Int,
  val versionName: String,
  val downloadPageUrl: String,
  val changelog: String,
)

suspend fun checkKairoUpdate(): Result<KairoUpdate?> =
  withContext(Dispatchers.IO) {
    var connection: HttpURLConnection? = null
    try {
      connection =
        (URL("https://niraj0017.github.io/Kairo-music-/version.json").openConnection()
            as HttpURLConnection)
          .apply {
            connectTimeout = 3_000
            readTimeout = 3_000
            requestMethod = "GET"
            setRequestProperty("Accept", "application/json")
          }
      if (connection.responseCode !in 200..299) {
        error("Update service returned HTTP ${connection.responseCode}")
      }

      val json =
        connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
      val payload = JSONObject(json)
      val versionCode = payload.getInt("versionCode")
      val versionName = payload.getString("versionName")
      val downloadPageUrl = payload.getString("downloadPageUrl")
      require(URL(downloadPageUrl).protocol == "https") {
        "Update download page must use HTTPS"
      }
      require(versionCode > 0 && versionName.isNotBlank())

      Result.success(
        KairoUpdate(
          versionCode = versionCode,
          versionName = versionName,
          downloadPageUrl = downloadPageUrl,
          changelog = payload.optString("changelog"),
        ),
      )
    } catch (error: Throwable) {
      if (error is CancellationException) throw error
      Result.failure(error)
    } finally {
      connection?.disconnect()
    }
  }
