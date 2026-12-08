package tv.own.owntv.features.movies

import kotlinx.coroutines.CancellationException
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import android.util.JsonReader
import android.util.JsonToken
import tv.own.owntv.core.database.entity.SourceEntity
import tv.own.owntv.core.metadata.CastMember
import tv.own.owntv.core.model.SourceType
import tv.own.owntv.core.network.HttpClient

internal data class MovieProviderDetails(val plot: String?, val cast: List<CastMember>)

/** Xtream's catalogue can omit fields which the individual title endpoint returns. */
internal suspend fun loadMovieProviderDetails(
    source: SourceEntity,
    remoteId: String?,
    http: HttpClient,
    series: Boolean = false,
): MovieProviderDetails? {
    if (source.type != SourceType.XTREAM || remoteId.isNullOrBlank()) return null
    val username = source.username ?: return null
    val password = source.password ?: return null
    val base = source.url.trimEnd('/').toHttpUrlOrNull() ?: return null
    val url = base.newBuilder()
        .addPathSegment("player_api.php")
        .addQueryParameter("username", username)
        .addQueryParameter("password", password)
        .addQueryParameter("action", if (series) "get_series_info" else "get_vod_info")
        .addQueryParameter(if (series) "series_id" else "vod_id", remoteId)
        .build()
    val headers = source.httpReferer?.takeIf { it.isNotBlank() }?.let { mapOf("Referer" to it) }.orEmpty()
    return try {
        http.get(url.toString(), source.userAgent, maxAttempts = 1, headers = headers) { input ->
            JsonReader(input.bufferedReader()).use { reader ->
                reader.beginObject()
                while (reader.hasNext()) {
                    if (reader.nextName() == "info" && reader.peek() == JsonToken.BEGIN_OBJECT) {
                        return@use readProviderInfo(reader)
                    }
                    reader.skipValue()
                }
                null
            }
        }
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        null
    }
}

private fun readProviderInfo(reader: JsonReader): MovieProviderDetails {
    val fields = mutableMapOf<String, String>()
    reader.beginObject()
    while (reader.hasNext()) {
        val name = reader.nextName()
        if (reader.peek() == JsonToken.STRING) {
            reader.nextString().trim().takeIf(String::isNotEmpty)?.let { fields[name] = it }
        } else {
            reader.skipValue()
        }
    }
    reader.endObject()
    val cast = (fields["cast"] ?: fields["actors"]).orEmpty().split(',')
        .map(String::trim).filter(String::isNotEmpty).distinct().take(20).map { CastMember(it) }
    return MovieProviderDetails(fields["plot"] ?: fields["description"] ?: fields["overview"], cast)
}
