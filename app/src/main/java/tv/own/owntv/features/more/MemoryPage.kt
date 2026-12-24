package tv.own.owntv.features.more

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import tv.own.owntv.ui.components.BrandMark
import tv.own.owntv.ui.components.rememberAppliedIcon
import tv.own.owntv.ui.stage.StageFocus
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.tv.material3.Text
import kotlinx.coroutines.delay
import tv.own.owntv.R
import tv.own.owntv.ui.components.OwnTVIcon
import tv.own.owntv.ui.stage.StageSurface
import tv.own.owntv.ui.theme.*

private val symbols = listOf(OwnTVIcon.STAR, OwnTVIcon.FAVORITE, OwnTVIcon.AUDIO,
    OwnTVIcon.LIVE_TV, OwnTVIcon.HEADPHONES, OwnTVIcon.PLAY)

private fun deal() = List(12) { it % 6 }.shuffled().toIntArray()

@Composable
internal fun MemoryPage(entry: FocusRequester, profile: String) = key(profile) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("memory_scores", Context.MODE_PRIVATE) }
    var best by remember { mutableIntStateOf(prefs.getInt(profile, 0)) }
    var deck by rememberSaveable { mutableStateOf(deal()) }
    var first by rememberSaveable { mutableIntStateOf(-1) }
    var second by rememberSaveable { mutableIntStateOf(-1) }
    var matched by rememberSaveable { mutableIntStateOf(0) }
    var moves by rememberSaveable { mutableIntStateOf(0) }
    val pairs = matched.countOneBits()
    val reset = remember { FocusRequester() }
    val accent = stageAccent
    val logo = rememberAppliedIcon()
    val shape = RoundedCornerShape(24.mpx)
    val back = remember { Brush.linearGradient(listOf(Color(0xFF29396D), Color(0xFF242044), Color(0xFF392966))) }
    val colors = remember { listOf(Color(0xFFFFCF65), Color(0xFFFF829C), Color(0xFF72E4D6),
        Color(0xFF75CFFF), Color(0xFFC9A3FF), Color(0xFFADF599)) }
    val labels = stringResource(R.string.memory_symbols).split('|')

    LaunchedEffect(second) {
        if (second >= 0) {
            delay(950)
            first = -1
            second = -1
        }
    }
    LaunchedEffect(pairs) {
        if (pairs == 6) reset.requestFocus()
    }

    fun flip(i: Int) {
        val bit = 1 shl deck[i]
        if (second >= 0 || first == i || matched and bit != 0) return
        if (first < 0) {
            first = i
            return
        }
        moves++
        if (deck[first] != deck[i]) {
            second = i
            return
        }
        matched = matched or bit
        first = -1
        if (matched.countOneBits() == 6 && (best == 0 || moves < best)) {
            best = moves
            prefs.edit().putInt(profile, best).apply()
        }
    }

    Column(Modifier.fillMaxSize().padding(bottom = 48.mpx), verticalArrangement = Arrangement.spacedBy(20.mpx)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.memory_title), style = stageText(38, 800), color = StageColors.Text)
            Spacer(Modifier.weight(1f))
            Text(stringResource(R.string.memory_stats, pairs, moves), style = stageText(23, 700), color = accent.accent)
        }
        Text(stringResource(if (pairs == 6) R.string.memory_win else R.string.memory_help),
            style = stageText(22, 600), color = StageColors.Muted)
        repeat(3) { row ->
            Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(20.mpx)) {
                repeat(4) { column ->
                    val i = row * 4 + column
                    val found = matched and (1 shl deck[i]) != 0
                    val open = found || first == i || second == i
                    val color = colors[deck[i]]
                    val face = Modifier.background(Color(0xFF131727), shape)
                        .background(color.copy(alpha = if (found) .14f else .05f), shape)
                        .border(2.mpx, color.copy(alpha = .6f), shape)
                    StageSurface(
                        onClick = { flip(i) }, radius = 24.mpx,
                        modifier = Modifier.weight(1f).fillMaxHeight()
                            .then(if (i == 0) Modifier.focusRequester(entry) else Modifier)
                            .semantics { contentDescription = if (open) labels[deck[i]] else (i + 1).toString() },
                        focusStyle = StageFocus.PRIMARY,
                        idle = if (open) face else Modifier.background(back, shape)
                            .border(2.mpx, Color.White.copy(alpha = .13f), shape),
                        contentAlignment = Alignment.Center,
                    ) { focused ->
                        val ink = if (focused) accent.onAccent else color
                        if (open) OwnTVIcon(symbols[deck[i]], ink, Modifier.size(78.mpx), filled = true)
                        else BrandMark(logo, 90.mpx, followAccent = false)
                        if (found) Text("✓", modifier = Modifier.align(Alignment.TopEnd).padding(14.mpx),
                            style = stageText(24, 800), color = ink)
                    }
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (best > 0) Text(stringResource(R.string.memory_record, best), style = stageText(21, 700), color = StageColors.Text)
            Spacer(Modifier.weight(1f))
            StageSurface(
                onClick = {
                    first = -1
                    second = -1
                    moves = 0
                    matched = 0
                    deck = deal()
                    entry.requestFocus()
                },
                radius = 18.mpx, modifier = Modifier.focusRequester(reset),
                idle = Modifier.background(StageColors.ControlFill, RoundedCornerShape(18.mpx)),
            ) { focused ->
                Text(stringResource(R.string.memory_reset), Modifier.padding(horizontal = 34.mpx, vertical = 16.mpx),
                    style = stageText(21, 700), color = if (focused) accent.onAccent else StageColors.Text)
            }
        }
    }
}
