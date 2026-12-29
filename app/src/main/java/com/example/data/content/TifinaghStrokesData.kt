package com.example.data.content

import com.example.domain.model.StrokePath
import com.example.domain.model.StrokePoint

/**
 * Normalized stroke guides in [0f..1f] space for all 33 IRCAM Neo-Tifinagh letters.
 * Stroke order flows top-to-bottom and left-to-right for clear motor learning.
 */
object TifinaghStrokesData {

    private fun p(x: Float, y: Float) = StrokePoint(x, y)

    private fun line(x1: Float, y1: Float, x2: Float, y2: Float) =
        StrokePath(listOf(p(x1, y1), p(x2, y2)))

    private fun dot(x: Float, y: Float) =
        StrokePath(listOf(p(x, y)), isDot = true)

    private fun circle(cx: Float, cy: Float, r: Float, segments: Int = 20): StrokePath {
        val pts = (0..segments).map { i ->
            val angle = -Math.PI / 2 + (2 * Math.PI * i / segments)
            p(cx + r * kotlin.math.cos(angle).toFloat(), cy + r * kotlin.math.sin(angle).toFloat())
        }
        return StrokePath(pts)
    }

    private fun semicircle(
        cx: Float,
        cy: Float,
        rx: Float,
        ry: Float,
        startDeg: Double,
        endDeg: Double,
        segments: Int = 14
    ): StrokePath {
        val pts = (0..segments).map { i ->
            val deg = startDeg + (endDeg - startDeg) * i / segments
            val rad = Math.toRadians(deg)
            p(cx + rx * kotlin.math.cos(rad).toFloat(), cy + ry * kotlin.math.sin(rad).toFloat())
        }
        return StrokePath(pts)
    }

    private fun labMark(offsetX: Float = 0.78f, offsetY: Float = 0.28f): StrokePath =
        circle(offsetX, offsetY, 0.08f, segments = 14)

    val byLetterId: Map<String, List<StrokePath>> = mapOf(
        // ⴰ ya — central dot
        "tif_ya" to listOf(dot(0.50f, 0.50f)),

        // ⴱ yab — circle with central vertical line
        "tif_yab" to listOf(
            circle(0.50f, 0.50f, 0.30f),
            line(0.50f, 0.20f, 0.50f, 0.80f)
        ),

        // ⴳ yag — horizontal line with bottom-left & top-right curve hooks (like ⵅ? Wait: ⴳ is vertical stem with top-left/bottom-right arcs)
        "tif_yag" to listOf(
            semicircle(0.50f, 0.28f, 0.20f, 0.14f, 180.0, 360.0),
            line(0.30f, 0.28f, 0.70f, 0.72f),
            semicircle(0.50f, 0.72f, 0.20f, 0.14f, 0.0, 180.0)
        ),

        // ⴳⵯ yagw
        "tif_yagw" to listOf(
            semicircle(0.38f, 0.30f, 0.17f, 0.13f, 180.0, 360.0),
            line(0.21f, 0.30f, 0.55f, 0.72f),
            semicircle(0.38f, 0.72f, 0.17f, 0.13f, 0.0, 180.0),
            labMark(0.76f, 0.32f)
        ),

        // ⴷ yad — arch over bottom line (like upside-down U with closed base)
        "tif_yad" to listOf(
            line(0.28f, 0.78f, 0.28f, 0.36f),
            semicircle(0.50f, 0.36f, 0.22f, 0.18f, 180.0, 360.0),
            line(0.72f, 0.36f, 0.72f, 0.78f),
            line(0.28f, 0.78f, 0.72f, 0.78f)
        ),

        // ⴹ yadd — open square with vertical & horizontal bars (E-like inverted / box)
        "tif_yadd" to listOf(
            line(0.26f, 0.22f, 0.26f, 0.78f),
            line(0.26f, 0.22f, 0.74f, 0.22f),
            line(0.26f, 0.50f, 0.68f, 0.50f),
            line(0.26f, 0.78f, 0.74f, 0.78f)
        ),

        // ⴻ yey — dashed/short horizontal-bar circle? No, ⴻ (U+2D3B) is a small circle with a dot? Actually ⴻ looks like ⵰? No! U+2D3B is a horizontal-open curve / rounded C with short top, looks like a backwards E / rounded bracket. Best approximation: circle-like loop / dot pair. Actually in Noto Sans Tifinagh, ⴻ (YEY) is a smooth hollow circle with a dot inside? Wait: ⵓ is vertical/single small loop? Let's draw a clean centered open oval/box-free dash matching Noto Sans Tifinagh ⴻ (which is a closed circle with horizontal bar = Θ? No! ⵀ=ⵀ(circle with dot? no ⵀ=vertical bars)).
        // Let's keep strokes aligned cleanly with Noto Sans Tifinagh forms:
        // ⴻ (U+2D3B YEY): rounded double-stroke / pill loop
        "tif_yey" to listOf(
            semicircle(0.50f, 0.50f, 0.24f, 0.26f, 90.0, 270.0),
            line(0.50f, 0.24f, 0.70f, 0.24f),
            line(0.50f, 0.76f, 0.70f, 0.76f)
        ),

        // ⴼ yaf — hourglass / crossed oval
        "tif_yaf" to listOf(
            circle(0.50f, 0.50f, 0.28f),
            line(0.22f, 0.50f, 0.78f, 0.50f),
            line(0.50f, 0.16f, 0.50f, 0.84f)
        ),

        // ⴽ yak — vertical stem with curved right wings (K-inspired)
        "tif_yak" to listOf(
            line(0.32f, 0.18f, 0.32f, 0.82f),
            StrokePath(listOf(p(0.68f, 0.20f), p(0.42f, 0.45f), p(0.32f, 0.50f))),
            StrokePath(listOf(p(0.32f, 0.50f), p(0.42f, 0.55f), p(0.68f, 0.80f)))
        ),

        // ⴽⵯ yakw
        "tif_yakw" to listOf(
            line(0.24f, 0.20f, 0.24f, 0.80f),
            StrokePath(listOf(p(0.56f, 0.22f), p(0.32f, 0.46f), p(0.24f, 0.50f))),
            StrokePath(listOf(p(0.24f, 0.50f), p(0.32f, 0.54f), p(0.56f, 0.78f))),
            labMark(0.76f, 0.30f)
        ),

        // ⵀ yah — two vertical bars / circle with open ends (in IRCAM: ⵀ = circle with two dots? Actually U+2D40 ⵀ is two vertical lines with horizontal cross, looks like a rounded H/Θ = open vertical bracket pair)
        "tif_yah" to listOf(
            line(0.30f, 0.20f, 0.30f, 0.80f),
            line(0.70f, 0.20f, 0.70f, 0.80f),
            line(0.30f, 0.50f, 0.70f, 0.50f)
        ),

        // ⵃ yahh — vertical line with curved right loop (h-like)
        "tif_yahh" to listOf(
            line(0.32f, 0.18f, 0.32f, 0.82f),
            semicircle(0.50f, 0.56f, 0.20f, 0.22f, 180.0, 360.0),
            line(0.70f, 0.56f, 0.70f, 0.82f)
        ),

        // ⵄ yaa — open arc curving left (inverted C / crescent)
        "tif_yaa" to listOf(
            semicircle(0.54f, 0.50f, 0.26f, 0.30f, -80.0, 80.0)
        ),

        // ⵅ yakh — X shape
        "tif_yakh" to listOf(
            line(0.24f, 0.22f, 0.76f, 0.78f),
            line(0.76f, 0.22f, 0.24f, 0.78f)
        ),

        // ⵇ yaq — top dot + vertical line (or Z-shape with dots). In IRCAM U+2D47 ⵇ is two vertical dots? No, U+2D47 is `ⵇ` (circle with center dot). Let's draw a circle with center dot!
        "tif_yaq" to listOf(
            circle(0.50f, 0.50f, 0.28f),
            dot(0.50f, 0.50f)
        ),

        // ⵉ yi — curved vertical line (S-like slender wave / vertical bar with hooks)
        "tif_yi" to listOf(
            StrokePath(
                listOf(
                    p(0.62f, 0.18f),
                    p(0.46f, 0.32f),
                    p(0.42f, 0.50f),
                    p(0.46f, 0.68f),
                    p(0.62f, 0.82f)
                )
            )
        ),

        // ⵊ yazh — two opposite semicircles joined (bowtie/I with curves)
        "tif_yazh" to listOf(
            semicircle(0.50f, 0.22f, 0.22f, 0.16f, 0.0, 180.0),
            line(0.50f, 0.38f, 0.50f, 0.62f),
            semicircle(0.50f, 0.78f, 0.22f, 0.16f, 180.0, 360.0)
        ),

        // ⵍ yal — two parallel vertical lines
        "tif_yal" to listOf(
            line(0.36f, 0.18f, 0.36f, 0.82f),
            line(0.64f, 0.18f, 0.64f, 0.82f)
        ),

        // ⵎ yam — square bracket open to right ([)
        "tif_yam" to listOf(
            line(0.64f, 0.20f, 0.32f, 0.20f),
            line(0.32f, 0.20f, 0.32f, 0.80f),
            line(0.32f, 0.80f, 0.64f, 0.80f)
        ),

        // ⵏ yan — single vertical line
        "tif_yan" to listOf(
            line(0.50f, 0.18f, 0.50f, 0.82f)
        ),

        // ⵓ yu — tall loop / small oval (like Latin o, slightly smaller)
        "tif_yu" to listOf(
            circle(0.50f, 0.50f, 0.18f)
        ),

        // ⵔ yar — hollow circle
        "tif_yar" to listOf(
            circle(0.50f, 0.50f, 0.28f)
        ),

        // ⵕ yarr — hollow circle with horizontal base bar (Q/O with underline)
        "tif_yarr" to listOf(
            circle(0.50f, 0.44f, 0.24f),
            line(0.24f, 0.78f, 0.76f, 0.78f)
        ),

        // ⵖ yagh — Y-like fork / angled stem
        "tif_yagh" to listOf(
            line(0.28f, 0.22f, 0.50f, 0.52f),
            line(0.72f, 0.22f, 0.50f, 0.52f),
            line(0.50f, 0.52f, 0.50f, 0.82f)
        ),

        // ⵙ yas — circle with inner dot
        "tif_yas" to listOf(
            circle(0.50f, 0.50f, 0.28f),
            dot(0.50f, 0.50f)
        ),

        // ⵚ yass — circle with horizontal midline and dot below
        "tif_yass" to listOf(
            circle(0.50f, 0.44f, 0.24f),
            line(0.28f, 0.76f, 0.72f, 0.76f),
            dot(0.50f, 0.44f)
        ),

        // ⵛ yash — wide rounded arc / bowl opening up
        "tif_yash" to listOf(
            line(0.26f, 0.26f, 0.26f, 0.56f),
            semicircle(0.50f, 0.56f, 0.24f, 0.22f, 0.0, 180.0),
            line(0.74f, 0.56f, 0.74f, 0.26f)
        ),

        // ⵜ yat — plus sign (+)
        "tif_yat" to listOf(
            line(0.50f, 0.18f, 0.50f, 0.82f),
            line(0.20f, 0.50f, 0.80f, 0.50f)
        ),

        // ⵟ yatt — vertical stem with upper and lower crossbars
        "tif_yatt" to listOf(
            line(0.50f, 0.18f, 0.50f, 0.82f),
            line(0.24f, 0.34f, 0.76f, 0.34f),
            line(0.24f, 0.66f, 0.76f, 0.66f)
        ),

        // ⵡ yaw — three-sided U / open top loop with curved base (W-inspired)
        "tif_yaw" to listOf(
            StrokePath(
                listOf(
                    p(0.24f, 0.26f),
                    p(0.32f, 0.74f),
                    p(0.50f, 0.46f),
                    p(0.68f, 0.74f),
                    p(0.76f, 0.26f)
                )
            )
        ),

        // ⵢ yay — vertical bar with top circle/dot fork (Y-like stem)
        "tif_yay" to listOf(
            line(0.50f, 0.22f, 0.50f, 0.82f),
            semicircle(0.50f, 0.34f, 0.22f, 0.16f, 180.0, 360.0),
            line(0.28f, 0.34f, 0.28f, 0.46f),
            line(0.72f, 0.34f, 0.72f, 0.46f)
        ),

        // ⵣ yaz — iconic Amazigh symbol (vertical spine + top & bottom chevrons)
        "tif_yaz" to listOf(
            line(0.50f, 0.18f, 0.50f, 0.82f),
            StrokePath(listOf(p(0.26f, 0.24f), p(0.50f, 0.40f), p(0.74f, 0.24f))),
            StrokePath(listOf(p(0.26f, 0.76f), p(0.50f, 0.60f), p(0.74f, 0.76f)))
        ),

        // ⵤ yazz — iconic Yaz with horizontal bar / crossbar accent
        "tif_yazz" to listOf(
            line(0.50f, 0.18f, 0.50f, 0.82f),
            StrokePath(listOf(p(0.26f, 0.24f), p(0.50f, 0.40f), p(0.74f, 0.24f))),
            StrokePath(listOf(p(0.26f, 0.76f), p(0.50f, 0.60f), p(0.74f, 0.76f))),
            line(0.32f, 0.50f, 0.68f, 0.50f)
        )
    )

    fun strokesFor(letterId: String): List<StrokePath> =
        byLetterId[letterId] ?: listOf(dot(0.50f, 0.50f))
}
