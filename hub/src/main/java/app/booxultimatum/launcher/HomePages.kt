package app.booxultimatum.launcher

import android.content.Context
import app.booxultimatum.R
import org.json.JSONArray
import org.json.JSONObject

/** Stable identities outlive names, icon changes, tab order and hiding a page. */
enum class PageType(val label: Int, val icon: PageIcon, val widgets: List<WidgetKind>, val packages: List<String>) {
    Reading(R.string.hp_reading, PageIcon.Book, listOf(WidgetKind.Reading, WidgetKind.Battery),
        listOf("boox:library", "com.onyx.kreader", "boox:notes", "boox:storage", "com.android.chrome", "app.booxultimatum")),
    Study(R.string.hp_study, PageIcon.Study, listOf(WidgetKind.Agenda, WidgetKind.Tasks, WidgetKind.Focus),
        listOf("boox:notes", "boox:library", "com.onyx.kreader", "com.google.android.calendar", "com.google.android.apps.docs", "com.android.chrome", "boox:storage")),
    Work(R.string.hp_work, PageIcon.Bag, listOf(WidgetKind.Tasks, WidgetKind.Note, WidgetKind.Alarm),
        listOf("com.google.android.gm", "com.google.android.calendar", "com.google.android.apps.docs", "boox:notes", "boox:storage", "com.android.chrome", "com.android.settings")),
    Drawing(R.string.hp_drawing, PageIcon.Nib, listOf(WidgetKind.Sketch, WidgetKind.File),
        listOf("app.booxultimatum.nib", "com.adsk.sketchbook", "com.onyx.gallery", "boox:notes", "boox:storage", "app.booxultimatum")),
    Original(R.string.hp_original, PageIcon.Home, emptyList(), emptyList()),
    Blank(R.string.hp_new, PageIcon.Grid, emptyList(), emptyList());

    fun shelf(): List<WidgetSpec> = widgets.map { WidgetSpec(WidgetStore.newId(), it, if (widgets.size == 3) 3 else 1) }
}

enum class PageIcon(val label: Int) {
    Book(R.string.hp_reading), Study(R.string.hp_study), Bag(R.string.hp_work), Nib(R.string.hp_drawing),
    Home(R.string.hp_original), Grid(R.string.l_grid), Pen(R.string.w_note), Clock(R.string.w_clock),
    Star(R.string.hp_star), Camera(R.string.hp_camera), Moon(R.string.hp_moon), Heart(R.string.hp_heart),
}

enum class ShelfPosition { Auto, Above, Beside }

data class HomePage(
    val id: String,
    val type: PageType,
    val name: String = "",
    val icon: PageIcon = type.icon,
    val hidden: Boolean = false,
    val position: ShelfPosition = ShelfPosition.Auto,
) {
    fun label(context: Context) = name.ifBlank { context.getString(type.label) }
}

data class PageBook(val entries: List<HomePage>, val active: String) {
    val visible = entries.filterNot { it.hidden }
    val selected = visible.firstOrNull { it.id == active } ?: visible.first()
    fun select(id: String): PageBook = if (visible.any { it.id == id }) copy(active = id) else this
    fun rename(id: String, name: String, icon: PageIcon) = copy(entries = entries.map {
        if (it.id == id) it.copy(name = name.trim(), icon = icon) else it
    })
    fun add(page: HomePage) = copy(entries = entries + page, active = page.id)
    fun show(id: String, show: Boolean): PageBook {
        val next = entries.map { if (it.id == id) it.copy(hidden = !show) else it }
        val first = next.firstOrNull { !it.hidden } ?: return this
        return PageBook(next, if (show) id else if (active == id) first.id else active)
    }
    fun arrange(position: ShelfPosition) = copy(entries = entries.map { if (it == selected) it.copy(position = position) else it })
    fun deleteCustom(id: String): PageBook {
        val row = entries.firstOrNull { it.id == id && it.type == PageType.Blank } ?: return this
        val next = entries - row
        val first = next.firstOrNull { !it.hidden } ?: return this
        return PageBook(next, if (active == id) first.id else active)
    }
    fun move(id: String, delta: Int): PageBook {
        val at = visible.indexOfFirst { it.id == id }
        val target = visible.getOrNull(at + delta) ?: return this
        if (at < 0) return this
        val next = entries.toMutableList()
        java.util.Collections.swap(next, entries.indexOf(visible[at]), entries.indexOf(target))
        return copy(entries = next)
    }
    fun encode(): String = JSONObject().put("active", selected.id).put("pages", JSONArray().apply {
        entries.forEach { p ->
            put(JSONObject().put("id", p.id).put("type", p.type.name).put("name", p.name)
                .put("icon", p.icon.name).put("hidden", p.hidden).put("position", p.position.name))
        }
    }).toString()

    companion object {
        fun defaults(upgrade: Boolean): PageBook {
            val pages = PageType.entries.filter { it != PageType.Blank && (upgrade || it != PageType.Original) }
                .map { HomePage(it.name, it) }
            return PageBook(pages, pages.first().id)
        }

        fun decode(raw: String): PageBook {
            val obj = JSONObject(raw)
            val pages = obj.getJSONArray("pages")
            val items = List(pages.length()) { i ->
                val p = pages.getJSONObject(i)
                val type = PageType.valueOf(p.getString("type"))
                HomePage(p.getString("id"), type, p.optString("name"), PageIcon.valueOf(p.getString("icon")), p.optBoolean("hidden"),
                    runCatching { ShelfPosition.valueOf(p.optString("position")) }.getOrDefault(ShelfPosition.Auto))
            }
            require(items.any { !it.hidden } && items.distinctBy { it.id }.size == items.size)
            return PageBook(items, obj.optString("active")).let { it.select(it.selected.id) }
        }
    }
}

class HomePages(private val context: Context) {
    private val prefs = context.getSharedPreferences("home_pages", Context.MODE_PRIVATE)
    fun load(): PageBook {
        val raw = prefs.getString("pages", null)
        if (raw != null) return runCatching { PageBook.decode(raw) }.getOrElse { PageBook.defaults(true) }
        // Keep the old home and its AppWidgetHost ids intact. Only copy pins, folders and the grid to Reading.
        val legacy = LauncherStore(context)
        val upgrade = legacy.seeded() || context.getSharedPreferences("launcher_widgets", Context.MODE_PRIVATE).contains("widgets")
        val pages = PageBook.defaults(upgrade)
        if (upgrade) {
            val reading = LauncherStore(context, pages.selected)
            reading.save(legacy.load())
            reading.markSeeded()
        }
        save(pages)
        return pages
    }
    fun save(pages: PageBook) = prefs.edit().putString("pages", pages.encode()).apply()
}
