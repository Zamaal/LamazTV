package tv.own.owntv.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.koinInject
import tv.own.owntv.R
import tv.own.owntv.core.brand.AppIcon
import tv.own.owntv.core.brand.AppIconSwitcher
import tv.own.owntv.core.brand.PixelMark as CorePixelMark
import tv.own.owntv.core.settings.SettingsRepository
import tv.own.owntv.ui.theme.stageAccent

/**
 * The icon colour the launcher shows right now. The in-app logo follows it, not the saved choice, so
 * logo and home-screen icon change together after the restart.
 */
@Composable
fun rememberAppliedIcon(): AppIcon {
    val context = LocalContext.current
    return remember(context) { AppIconSwitcher.applied(context) }
}

/** Settings › Accent-colored logo: the play triangle of every in-app logo in the accent (default on). */
@Composable
private fun accentTriangle(): Color? {
    val settings: SettingsRepository = koinInject()
    val on by settings.brandAccentTriangle.collectAsStateWithLifecycle(initialValue = true)
    return if (on) stageAccent.accent else null
}

/**
 * LamazTV mark with the selected icon colour. Pixel keeps its dot-matrix style.
 * With Accent-colored logo on, the play triangle takes the selected theme accent.
 * [followAccent] false draws the icon as the launcher shows it (the icon pickers).
 */
@Composable
fun BrandMark(icon: AppIcon, size: Dp, modifier: Modifier = Modifier, followAccent: Boolean = true) {
    val selected = if (icon == AppIcon.EGGSHELL) Color(0xFFB89BFF) else Color(icon.accent)
    val accent = accentTriangle().takeIf { followAccent } ?: selected
    val pixel = icon == AppIcon.PIXEL && size > 32.dp
    val hat = painterResource(R.drawable.lamaz_christmas_hat)
    Canvas(modifier.size(size).drawWithContent {
        drawContent()
        val edge = this.size.minDimension
        with(hat) { draw(Size(edge, edge)) }
    }) {
        val unit = this.size.minDimension / 108f
        drawRoundRect(
            color = Color(0xFF252134),
            topLeft = Offset(5 * unit, 5 * unit),
            size = androidx.compose.ui.geometry.Size(98 * unit, 98 * unit),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(22 * unit),
        )
        val l = androidx.compose.ui.graphics.Path().apply {
            moveTo(24*unit, 24*unit); lineTo(40*unit, 24*unit); lineTo(40*unit, 70*unit)
            lineTo(68*unit, 70*unit); lineTo(84*unit, 86*unit); lineTo(24*unit, 86*unit); close()
        }
        val play = androidx.compose.ui.graphics.Path().apply {
            moveTo(51*unit, 24*unit); lineTo(85*unit,45*unit); lineTo(51*unit,66*unit); close()
        }
        if (pixel) {
            for (row in 0..6) for (col in 0..6) {
                val x = 27 + col * 9
                val y = 27 + row * 9
                when {
                    col <= 1 || row >= 5 -> drawCircle(selected, 3.2f * unit, Offset(x * unit, y * unit))
                    col in 3..6 && kotlin.math.abs(row - 2) <= 6 - col -> drawCircle(accent, 3.2f * unit, Offset(x * unit, y * unit))
                }
            }
        } else {
            drawPath(l, selected)
            drawPath(play, accent)
        }
    }
}

/**
 * "Pixel": the dot-matrix TV set (core's [CorePixelMark], the same grid as `owntv_mark_pixel`), the dots
 * of the play triangle in [triangle].
 */
@Composable
fun PixelMark(modifier: Modifier = Modifier, triangle: Color = stageAccent.accent) {
    Canvas(modifier) {
        val u = size.minDimension / 100f
        CorePixelMark.dots.forEach { d ->
            val color = when (d.kind) {
                CorePixelMark.Kind.BODY -> PixelBody
                CorePixelMark.Kind.TRIANGLE -> triangle
                CorePixelMark.Kind.SIDE -> PixelSide
            }
            drawCircle(color, CorePixelMark.DOT_RADIUS * u, Offset(d.x * u, d.y * u))
        }
        drawCircle(PixelPower, CorePixelMark.POWER_RADIUS * u, Offset(CorePixelMark.POWER_X * u, CorePixelMark.POWER_Y * u))
    }
}

private val PixelBody = Color(CorePixelMark.BODY)
private val PixelSide = Color(CorePixelMark.SIDE)
private val PixelPower = Color(CorePixelMark.POWER)

/**
 * LamazTV wordmark: "Lamaz" in the main text colour and "TV" in the accent.
 */
@Composable
fun Wordmark(width: Dp, modifier: Modifier = Modifier, tv: Color = stageAccent.accent, own: Color = WordmarkCream) {
    val brand = stringResource(R.string.lamaz_wordmark_brand)
    val suffix = stringResource(R.string.lamaz_wordmark_suffix)
    androidx.compose.foundation.text.BasicText(
        text = androidx.compose.ui.text.buildAnnotatedString {
            pushStyle(androidx.compose.ui.text.SpanStyle(color = own))
            append(brand)
            pop()
            pushStyle(androidx.compose.ui.text.SpanStyle(color = tv))
            append(suffix)
            pop()
        },
        modifier = modifier.width(width),
        style = androidx.compose.ui.text.TextStyle(
            fontSize = (width.value * 0.205f).sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
            letterSpacing = (-0.6f).sp,
        ),
        maxLines = 1,
    )
}

val WordmarkCream = Color(0xFFFFF6EE)

/**
 * The lockup (Brand tab, C column): the mark, then the wordmark at 2.75 × the mark's width (62 →
 * 170 in the design). Side by side the gap is 0.23 × the mark (14 / 62); [stacked] (the preview pane)
 * puts the mark above with a 0.2 × gap.
 */
@Composable
fun BrandLockup(
    modifier: Modifier = Modifier,
    markSize: Int = 36,
    stacked: Boolean = false,
) {
    val icon = rememberAppliedIcon()
    val parts = @Composable {
        BrandMark(icon, markSize.dp)
        // On a light theme "own" takes the text colour; the cream is for dark surfaces.
        Wordmark((markSize * 2.75f).dp, own = if (tv.own.owntv.ui.theme.LocalStagePalette.current.isLight) tv.own.owntv.ui.theme.StageColors.Text else WordmarkCream)
    }
    if (stacked) {
        Column(
            modifier = modifier,
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy((markSize * 0.2f).dp),
        ) { parts() }
    } else {
        Row(
            modifier = modifier,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy((markSize * 0.23f).dp),
        ) { parts() }
    }
}
