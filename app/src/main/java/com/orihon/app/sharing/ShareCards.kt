package com.orihon.app.sharing

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.text.LineBreaker
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.orihon.app.BuildConfig
import com.orihon.app.R
import com.orihon.app.data.FoldContent
import com.orihon.app.data.OrihonRepository
import com.orihon.app.platform.SubjectAnchor
import com.orihon.app.platform.WallpaperRenderer
import com.orihon.core.ClockLayout
import com.orihon.core.ClockSettings
import com.orihon.core.FoldLabel
import com.orihon.core.PreludeSchedule
import com.orihon.core.RotationMode
import com.orihon.core.YearBook
import com.orihon.core.YearBookStatus
import java.io.File
import java.time.LocalDate
import java.time.Month
import java.time.Year
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.WeekFields
import java.util.Locale
import java.util.UUID

/**
 * Offline PNG exports. Call from a worker dispatcher, then launch the returned
 * ACTION_SEND intent through a chooser on the main thread. No message is sent
 * and no network request is made by this class.
 */
class ShareCards(context: Context) {
    private val context = context.applicationContext
    private val locale: Locale get() = context.resources.configuration.locales[0] ?: Locale.getDefault()
    private val display: Typeface = context.resources.getFont(R.font.fraunces_light)
    private val italic: Typeface = context.resources.getFont(R.font.fraunces_light_italic)
    private val sans: Typeface = context.resources.getFont(R.font.instrument_sans)

    /** A daily or entitled archive fold. Reference-date previews are visibly labelled. */
    fun fold(repository: OrihonRepository, entry: FoldContent, date: LocalDate): Intent {
        val prelude = entry.assetDirectory.startsWith("prelude-${PreludeSchedule.YEAR}/")
        val observedPrelude = prelude && repository.livedHistory(PreludeSchedule.YEAR)[date] == entry.fold.number &&
            repository.contentFor(entry.fold.number, PreludeSchedule.END) == entry
        require(repository.contentFor(entry.fold.number, date) == entry || observedPrelude) { "This fold is not in the selected period." }
        require(entry.artAvailable) { "This page needs an artwork update before it can be shared." }
        val today = LocalDate.now()
        val reference = repository.isReference()
        if (reference) {
            require(repository.settings.value.referenceNumber == entry.fold.number && repository.referenceDate() == date) {
                "The composition study and its catalogue date must match."
            }
        } else {
            require(!date.isAfter(today)) { "Tomorrow's page cannot be shared yet." }
            val shuffle = repository.effectiveMode(today) == RotationMode.SHUFFLE && repository.ownsEdition()
            if (!shuffle) {
                val page = repository.yearBook(today).firstOrNull { it.date == date }
                require(page?.fold?.number == entry.fold.number || observedPrelude ||
                    repository.livedHistory(repository.displayYear(date))[date] == entry.fold.number) {
                    "This archive page is not available to share."
                }
            }
        }
        val now = ZonedDateTime.now()
        val dark = repository.dark(now)
        val colour = colours(dark)
        val bitmap = WallpaperRenderer(context).use { renderer ->
            val scene = repository.previewScene(entry.fold.number, now).copy(
                subjectAssetPath = entry.assetPath(if (dark) "dark" else "light"), contentMissing = false,
                clock = noClock(), clockAnchor = SubjectAnchor(.5f, .15f, .66f), name = "", fieldNote = "",
            )
            renderer.renderBitmap(WIDTH, HEIGHT, scene, now)
        }
        try {
            val canvas = Canvas(bitmap)
            header(canvas, colour)
            block(canvas, "${entry.fold.id}  ·  ${formatDate(date)}", 72f, 158f, 936, 62, sans, 27f, 23f, colour.ink)
            block(canvas, entry.fold.name, 72f, 960f, 936, 132, italic, 68f, 40f, colour.ink, Layout.Alignment.ALIGN_CENTER)
            if (entry.note.isNotBlank() && entry.noteSource.startsWith("https://")) {
                block(canvas, entry.note, 112f, 1110f, 856, 120, sans, 31f, 24f, colour.ink, Layout.Alignment.ALIGN_CENTER)
            }
            val period = if (prelude) "Prelude 2027 · a December gift" else "A year, folded."
            footer(canvas, colour, if (BuildConfig.REFERENCE_CONTENT) "Composition study · preview artwork" else period)
            val text = if (BuildConfig.REFERENCE_CONTENT) {
                "Orihon composition study: ${entry.fold.name} (${entry.fold.id}), ${formatDate(date)}. Preview artwork; not an approved Edition."
            } else {
                val introduction = if (date == today) "Today's fold" else "A page from my Year Book"
                "$introduction: ${entry.fold.name} (${entry.fold.id}). Orihon, a year folded. $PLAY_LINK"
            }
            val citedText = if (entry.note.isNotBlank() && entry.noteSource.startsWith("https://")) {
                "$text\nField note source: ${entry.noteSource}"
            } else text
            return export(bitmap, "fold-${entry.fold.number}", citedText)
        } finally { bitmap.recycle() }
    }

    /** Seven dates ending today, including honest placeholders for inaccessible/missing art. */
    fun weekly(repository: OrihonRepository, today: LocalDate = LocalDate.now()): Intent {
        val end = repository.referenceDate() ?: today
        require(repository.isReference() || !end.isAfter(LocalDate.now())) { "A future week cannot be shared." }
        val start = end.minusDays(6)
        val pages = (repository.yearBook(start) + repository.yearBook(end))
            .mapNotNull { p -> p.date?.let { it to p } }.toMap()
        // History is namespaced by Edition, not by the year on the date. An owned
        // 2028 Edition can keep producing Shuffle days in 2029 and later years.
        val editionYear = repository.settings.value.edition
        val lived = repository.livedHistory(editionYear).mapValues { editionYear to it.value } +
            repository.livedHistory(PreludeSchedule.YEAR).mapValues { PreludeSchedule.YEAR to it.value }
        val now = ZonedDateTime.now()
        val colour = colours(repository.dark(now))
        val bitmap = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
        try {
            val canvas = Canvas(bitmap)
            canvas.drawColor(colour.background)
            header(canvas, colour)
            val week = end.get(WeekFields.ISO.weekOfWeekBasedYear())
            block(canvas, "Week $week · ${rangeDate(start, end)}", 72f, 158f, 936, 66, display, 43f, 30f, colour.ink)
            WallpaperRenderer(context).use { renderer ->
                repeat(7) { index ->
                    val date = start.plusDays(index.toLong())
                    val page = pages[date]
                    val livedEntry = lived[date]?.let { (period, number) ->
                        repository.contentFor(number, if (period == PreludeSchedule.YEAR) PreludeSchedule.END else date)
                    }?.takeIf { it.artAvailable }
                    val almanacEntry = page?.fold?.let { repository.contentFor(it.number, date) }
                        ?.takeIf { it.artAvailable && page?.status != YearBookStatus.FUTURE }
                    // A lived Shuffle fold belongs to this date even when the
                    // Almanac mapped a different species. Do not substitute it.
                    val entry = if (date in lived) livedEntry else if (repository.effectiveMode(date) == RotationMode.ALMANAC) almanacEntry else null
                    val column = if (index == 6) 1 else index % 3
                    val row = index / 3
                    val x = 72f + column * 318f
                    val y = 253f + row * 309f
                    val cellWidth = 300
                    block(canvas, date.format(DateTimeFormatter.ofPattern("d MMM", locale)), x, y, cellWidth, 30, sans, 22f, 20f, colour.ink, Layout.Alignment.ALIGN_CENTER)
                    if (entry != null) {
                        val scene = repository.previewScene(entry.fold.number, now).copy(
                            subjectAssetPath = entry.assetPath(if (colour.background == SUMI) "dark" else "light"), contentMissing = false,
                            clock = noClock(), clockAnchor = SubjectAnchor(.5f, .015f, .65f), name = "", fieldNote = "",
                        )
                        val art = renderer.renderBitmap(cellWidth, 204, scene, now)
                        try { canvas.drawBitmap(art, x, y + 33f, null) } finally { art.recycle() }
                        block(canvas, "${entry.fold.id} · ${entry.fold.name}", x + 6f, y + 241f, cellWidth - 12, 62,
                            sans, 23f, 18f, colour.ink, Layout.Alignment.ALIGN_CENTER)
                    } else {
                        foldedPlaceholder(canvas, x + 92f, y + 83f, colour)
                        val label = when {
                            date in lived -> "Awaiting an update"
                            page == null -> "Another Edition"
                            page.status == YearBookStatus.MISSED && page.fold == null -> "Page not opened"
                            repository.effectiveMode(date) == RotationMode.SHUFFLE -> "Page not opened"
                            page.status == YearBookStatus.AWAITING_LEAP_DAY -> "Awaiting 29 February"
                            else -> "Awaiting an update"
                        }
                        block(canvas, label, x + 6f, y + 241f, cellWidth - 12, 62, sans, 23f, 18f,
                            colour.muted, Layout.Alignment.ALIGN_CENTER)
                    }
                }
            }
            footer(canvas, colour, if (BuildConfig.REFERENCE_CONTENT) "Composition study · unavailable pages stay blank" else "Seven days, folded.")
            val text = if (BuildConfig.REFERENCE_CONTENT) {
                "Orihon composition study, ${rangeDate(start, end)}. Preview artwork; not an approved Edition."
            } else "My week in Orihon: ${rangeDate(start, end)}. A year, folded. $PLAY_LINK"
            return export(bitmap, "week-${end}", text)
        } finally { bitmap.recycle() }
    }

    /** Actual opened dates form the annual print. Blank dates reveal no future species. */
    fun year(repository: OrihonRepository, year: Int = repository.displayYear()): Intent {
        require(year == repository.displayYear()) { "Select this period before sharing its Year Book." }
        val today = repository.referenceDate() ?: LocalDate.now()
        val prelude = year == PreludeSchedule.YEAR
        val opened = repository.livedHistory(if (prelude) year else repository.settings.value.edition).keys
            .filterTo(mutableSetOf()) { it.year == year && !it.isAfter(today) && (!prelude || PreludeSchedule.contains(it)) }
        val total = if (prelude) 31 else YearBook.totalPages(year)
        val colour = colours(repository.dark())
        val bitmap = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
        try {
            val canvas = Canvas(bitmap)
            canvas.drawColor(colour.background)
            header(canvas, colour)
            block(canvas, if (prelude) "Prelude $year" else "$year, folded.", 72f, 183f, 936, 124, display, 91f, 65f, colour.ink, Layout.Alignment.ALIGN_CENTER)
            block(canvas, "$total pages. You opened ${opened.size}.", 72f, 329f, 936, 72,
                sans, 36f, 27f, colour.ink, Layout.Alignment.ALIGN_CENTER)
            val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colour.ink }
            val border = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colour.surface; style = Paint.Style.STROKE; strokeWidth = 2f }
            if (prelude) {
                block(canvas, Month.DECEMBER.getDisplayName(TextStyle.FULL, locale), 72f, 446f, 936, 54,
                    sans, 31f, 25f, colour.ink, Layout.Alignment.ALIGN_CENTER)
                for (day in 1..31) {
                    val date = LocalDate.of(year, 12, day)
                    val x = 124f + (day - 1) % 7 * 120f
                    val y = 535f + (day - 1) / 7 * 112f
                    val rectangle = RectF(x, y, x + 92f, y + 76f)
                    if (date in opened) canvas.drawRect(rectangle, fill)
                    else if (!date.isAfter(today)) canvas.drawRect(rectangle, border)
                    block(canvas, day.toString(), x, y + 24f, 92, 34, sans, 25f, 21f,
                        if (date in opened) colour.background else colour.muted, Layout.Alignment.ALIGN_CENTER)
                }
            } else for (month in 1..12) {
                val x = 104f + (month - 1) * 77f
                block(canvas, Month.of(month).getDisplayName(TextStyle.SHORT, locale), x - 25f, 446f, 69, 46,
                    sans, 19f, 14f, colour.ink, Layout.Alignment.ALIGN_CENTER)
                val length = Year.of(year).atMonth(month).lengthOfMonth()
                for (day in 1..length) {
                    val date = LocalDate.of(year, month, day)
                    val y = 512f + (day - 1) * 19.6f
                    val rectangle = RectF(x, y, x + 19f, y + 13f)
                    if (date in opened) canvas.drawRect(rectangle, fill)
                    else if (!date.isAfter(today)) canvas.drawRect(rectangle, border)
                    // Future dates remain blank. The month length itself is public calendar information.
                }
            }
            block(canvas, "Each filled page is a day you opened.", 72f, 1165f, 936, 65,
                sans, 27f, 22f, colour.muted, Layout.Alignment.ALIGN_CENTER)
            footer(canvas, colour, if (BuildConfig.REFERENCE_CONTENT) "Composition study · counts use local history"
                else if (prelude) "31 days, folded." else "A year, folded.")
            val text = if (BuildConfig.REFERENCE_CONTENT) {
                "Orihon Year Book composition study. $year has $total pages; local history records ${opened.size} opened."
            } else if (prelude) "Prelude $year. $total pages. I opened ${opened.size}. Orihon. $PLAY_LINK"
            else "$year, folded. $total pages. I opened ${opened.size}. Orihon. $PLAY_LINK"
            return export(bitmap, "year-$year", text)
        } finally { bitmap.recycle() }
    }

    private fun noClock() = ClockSettings(layout = ClockLayout.NONE, showDate = false, label = FoldLabel.HIDE)

    private fun header(canvas: Canvas, colours: Colours) {
        block(canvas, "orihon", 72f, 55f, 500, 83, display, 66f, 52f, colours.ink)
        val marker = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = SHU }
        canvas.drawRect(74f, 140f, 110f, 143f, marker)
    }

    private fun footer(canvas: Canvas, colours: Colours, text: String) {
        block(canvas, text, 72f, 1270f, 936, 46, sans, 25f, 20f, colours.muted, Layout.Alignment.ALIGN_CENTER)
    }

    private fun foldedPlaceholder(canvas: Canvas, left: Float, top: Float, colours: Colours) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colours.surface }
        val paper = Path().apply {
            moveTo(left, top); lineTo(left + 98f, top); lineTo(left + 124f, top + 26f)
            lineTo(left + 124f, top + 136f); lineTo(left, top + 136f); close()
        }
        canvas.drawPath(paper, paint)
        paint.color = colours.background
        val fold = Path().apply { moveTo(left + 98f, top); lineTo(left + 98f, top + 26f); lineTo(left + 124f, top + 26f); close() }
        canvas.drawPath(fold, paint)
        paint.color = colours.muted
        paint.alpha = 50
        paint.strokeWidth = 1.5f
        canvas.drawLine(left + 10f, top + 116f, left + 106f, top + 22f, paint)
    }

    /** Measure full shaped text, reduce size if needed, and never silently clip or ellipsize. */
    private fun block(canvas: Canvas, text: String, x: Float, y: Float, width: Int, maxHeight: Int,
                      face: Typeface, preferredSize: Float, minSize: Float, colour: Int,
                      alignment: Layout.Alignment = Layout.Alignment.ALIGN_NORMAL) {
        if (text.isBlank()) return
        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { typeface = face; color = colour }
        var size = preferredSize
        lateinit var layout: StaticLayout
        while (true) {
            paint.textSize = size
            layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, width)
                .setAlignment(alignment).setIncludePad(false)
                .setBreakStrategy(LineBreaker.BREAK_STRATEGY_HIGH_QUALITY)
                .setHyphenationFrequency(Layout.HYPHENATION_FREQUENCY_NONE).build()
            if (layout.height <= maxHeight || size <= minSize) break
            size = (size - 1f).coerceAtLeast(minSize)
        }
        check(layout.height <= maxHeight) { "The share card text needs a shorter localized label." }
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
    }

    private fun export(bitmap: Bitmap, stem: String, text: String): Intent {
        val folder = File(context.cacheDir, "shares").apply { check(isDirectory || mkdirs()) { "Could not prepare the share card." } }
        val cutoff = System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1_000
        folder.listFiles()?.filter { it.isFile && it.lastModified() < cutoff }?.forEach { it.delete() }
        val file = File(folder, "orihon-$stem-${UUID.randomUUID()}.png")
        try {
            file.outputStream().use { stream -> check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)) { "Could not save the share card." } }
        } catch (failure: Throwable) {
            file.delete()
            throw failure
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.files", file)
        return Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, text)
            putExtra(Intent.EXTRA_SUBJECT, "Orihon · A year, folded.")
            clipData = ClipData.newUri(context.contentResolver, "Orihon share card", uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    private fun formatDate(date: LocalDate) = date.format(DateTimeFormatter.ofPattern("d MMMM uuuu", locale))
    private fun rangeDate(first: LocalDate, last: LocalDate): String {
        val short = DateTimeFormatter.ofPattern("d MMM", locale)
        return if (first.year == last.year) "${first.format(short)} – ${last.format(short)} ${last.year}"
        else "${formatDate(first)} – ${formatDate(last)}"
    }

    private data class Colours(val background: Int, val ink: Int, val surface: Int, val muted: Int)
    private fun colours(dark: Boolean) = if (dark) Colours(SUMI, BONE, Color.rgb(59, 54, 47), Color.rgb(186, 178, 165))
        else Colours(KOZO, INK, WASHI, Color.rgb(101, 94, 83))

    companion object {
        const val WIDTH = 1080
        const val HEIGHT = 1350
        private const val PLAY_LINK = "https://play.google.com/store/apps/details?id=com.orihon.app"
        private val KOZO = Color.rgb(242, 237, 228)
        private val WASHI = Color.rgb(217, 210, 197)
        private val SUMI = Color.rgb(22, 19, 15)
        private val INK = Color.rgb(42, 38, 34)
        private val BONE = Color.rgb(232, 225, 212)
        private val SHU = Color.rgb(200, 68, 47)
    }
}
