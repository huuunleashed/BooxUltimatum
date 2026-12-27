package app.booxultimatum.launcher

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.mutableStateMapOf
import org.json.JSONArray
import org.json.JSONObject

data class TaskLine(val text: String, val done: Boolean = false)

/** One built-in widget's settings. The widget id, never the name or its grid position, is its key. */
data class CardData(
    val title: String = "",
    val uri: String = "",
    val fileName: String = "",
    val page: Int = 0,
    val total: Int = 0,
    val automatic: Boolean = true,
    /** A new reading widget follows NeoReader. Never silently replace an existing bookmark. */
    val followLast: Boolean = uri.isBlank() && page == 0 && automatic,
    val showCover: Boolean = true,
    val showNoteName: Boolean = true,
    val value: Int = 0,
    val date: Long? = null,
    val minutes: Int = 25,
    val until: Long = 0,
    val tasks: List<TaskLine> = emptyList(),
    val days: Set<Long> = emptySet(),
) {
    fun remaining(now: Long) = ((until - now + 59_999) / 60_000).coerceIn(0L, minutes.toLong()).toInt()
    fun progress(): Int? = if (total > 0 && page in 1..total) (100L * page / total).toInt() else null
    fun chooseDocument(link: String, label: String): CardData =
        if (link == uri) copy(followLast = false)
        else copy(uri = link, fileName = label, page = 0, total = 0, followLast = false)
    fun mark(day: Long) = copy(days = if (day in days) days - day else days + day)
    fun streak(day: Long): Int {
        var cursor = if (day in days) day else day - 1
        var length = 0
        while (cursor in days) { length++; cursor-- }
        return length
    }

    fun encode() = JSONObject().apply {
        put("title", title); put("uri", uri); put("file", fileName)
        put("page", page); put("total", total); put("automatic", automatic)
        put("followLast", followLast)
        put("showCover", showCover)
        put("showNoteName", showNoteName)
        put("value", value); put("date", date)
        put("minutes", minutes); put("until", until)
        put("tasks", JSONArray().apply {
            tasks.forEach { put(JSONObject().put("text", it.text).put("done", it.done)) }
        })
        put("days", JSONArray(days.toList()))
    }.toString()

    companion object {
        fun decode(raw: String): CardData {
            val obj = JSONObject(raw)
            val tasks = obj.optJSONArray("tasks") ?: JSONArray()
            val days = obj.optJSONArray("days") ?: JSONArray()
            return CardData(
                title = obj.optString("title"), uri = obj.optString("uri"), fileName = obj.optString("file"),
                page = obj.optInt("page"), total = obj.optInt("total"), value = obj.optInt("value"),
                automatic = obj.optBoolean("automatic", true),
                showCover = obj.optBoolean("showCover", true),
                showNoteName = obj.optBoolean("showNoteName", true),
                followLast = obj.optBoolean("followLast", obj.optString("uri").isBlank() &&
                    obj.optInt("page") == 0 && obj.optBoolean("automatic", true)),
                date = if (obj.isNull("date")) null else obj.optLong("date"),
                minutes = obj.optInt("minutes", 25).coerceIn(1, 180), until = obj.optLong("until"),
                tasks = List(tasks.length()) { tasks.getJSONObject(it).let { t -> TaskLine(t.getString("text"), t.optBoolean("done")) } },
                days = List(days.length()) { days.getLong(it) }.toSet(),
            )
        }
    }
}

class CardStore(context: Context) {
    private val app = context.applicationContext
    private val prefs = app.getSharedPreferences("home_cards", Context.MODE_PRIVATE)
    private val cache = mutableStateMapOf<String, CardData>()

    fun read(id: String): CardData = cache[id] ?: prefs.getString(id, null)?.let {
        runCatching { CardData.decode(it) }.getOrNull()
    } ?: CardData()

    fun delete(id: String) {
        if (read(id).uri.isNotEmpty()) write(id, CardData())
        prefs.edit().remove(id).apply()
        cache.remove(id)
    }

    fun write(id: String, data: CardData) {
        val oldUri = read(id).uri
        prefs.edit().putString(id, data.encode()).apply()
        cache[id] = data
        // Another page can point to the same document. Retain access until the last reference changes.
        if (oldUri.isNotEmpty() && oldUri != data.uri && prefs.all.values.none { raw ->
                runCatching { JSONObject(raw.toString()).optString("uri") }.getOrNull() == oldUri
            }) {
            runCatching { app.contentResolver.releasePersistableUriPermission(Uri.parse(oldUri), android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) }
        }
    }
}
