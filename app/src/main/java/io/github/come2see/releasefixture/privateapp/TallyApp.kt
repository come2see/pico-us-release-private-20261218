package io.github.come2see.releasefixture.privateapp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.HorizontalDivider
import com.pico.spatial.ui.design.Option
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.ProvideTextStyle
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.design.windows.TabBar
import java.time.LocalTime
import java.time.format.DateTimeFormatter

private val TABS = listOf("Counter", "History", "Settings")
private const val HISTORY_LIMIT = 30
private const val HISTORY_LINES = 8
private val TIME: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")

/** One completed increment: when it happened, the step used, and the running total. */
private class Entry(val time: String, val step: Int, val total: Int)

private val HistorySaver = listSaver<List<Entry>, String>(
    save = { list -> list.map { "${it.time}|${it.step}|${it.total}" } },
    restore = { saved ->
        saved.map { item ->
            val parts = item.split("|")
            Entry(parts[0], parts[1].toInt(), parts[2].toInt())
        }
    },
)

/** Counter, History and Settings pages inside the default spatial window container. */
@Composable
fun TallyApp() {
    var count by rememberSaveable { mutableIntStateOf(0) }
    var step by rememberSaveable { mutableIntStateOf(BuildConfig.COUNTER_STEP) }
    var page by rememberSaveable { mutableIntStateOf(0) }
    var history by rememberSaveable(stateSaver = HistorySaver) { mutableStateOf(emptyList<Entry>()) }

    fun addCount() {
        count += step
        history = (listOf(Entry(LocalTime.now().format(TIME), step, count)) + history).take(HISTORY_LIMIT)
    }

    fun undoLast() {
        val last = history.firstOrNull() ?: return
        count -= last.step
        history = history.drop(1)
    }

    PicoTheme {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                ProvideTextStyle(textStyle = PicoTheme.typography.titleLarge) {
                    Text(
                        text = "Release Test · ${BuildConfig.FIXTURE_KIND}",
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                    )
                }
                ProvideTextStyle(textStyle = PicoTheme.typography.bodyMedium) {
                    Text(
                        text = "Version ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                        modifier = Modifier.fillMaxWidth(),
                        color = PicoTheme.colorScheme.labelSecondary,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            TabBar {
                TABS.forEachIndexed { index, title ->
                    item(
                        selected = page == index,
                        onClick = { page = index },
                        mainContent = { Text(text = title) },
                    )
                }
            }
            HorizontalDivider(modifier = Modifier.fillMaxWidth())

            when (page) {
                0 -> CounterPage(count = count, step = step, onAdd = ::addCount)
                1 -> HistoryPage(
                    history = history,
                    canUndo = history.isNotEmpty(),
                    onUndo = ::undoLast,
                    onClear = { history = emptyList() },
                )
                else -> SettingsPage(
                    step = step,
                    onStepChange = { step = it },
                    onReset = {
                        count = 0
                        history = emptyList()
                    },
                )
            }
        }
    }
}

@Composable
private fun CounterPage(count: Int, step: Int, onAdd: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        ProvideTextStyle(textStyle = PicoTheme.typography.displayMedium) {
            Text(text = "Count: $count", textAlign = TextAlign.Center)
        }
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = onAdd,
            modifier = Modifier.fillMaxWidth().height(64.dp),
        ) {
            Text(text = "Add $step")
        }
    }
}

@Composable
private fun HistoryPage(
    history: List<Entry>,
    canUndo: Boolean,
    onUndo: () -> Unit,
    onClear: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 48.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().height(360.dp).background(PicoTheme.colorScheme.fillSecondary),
        ) {
            if (history.isEmpty()) {
                Text(
                    text = "No counts yet.\nTap Add on the Counter page.",
                    modifier = Modifier.align(Alignment.Center),
                    color = PicoTheme.colorScheme.labelSecondary,
                    textAlign = TextAlign.Center,
                )
            } else {
                Column(
                    modifier = Modifier.fillMaxSize().padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    history.take(HISTORY_LINES).forEach { entry ->
                        HistoryRow(entry)
                    }
                    if (history.size > HISTORY_LINES) {
                        Text(
                            text = "… and ${history.size - HISTORY_LINES} more",
                            color = PicoTheme.colorScheme.labelSecondary,
                        )
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            Button(onClick = onUndo, enabled = canUndo, modifier = Modifier.weight(1f).height(56.dp)) {
                Text(text = "Undo")
            }
            Button(onClick = onClear, enabled = canUndo, modifier = Modifier.weight(1f).height(56.dp)) {
                Text(text = "Clear")
            }
        }
    }
}

@Composable
private fun HistoryRow(entry: Entry) {
    ProvideTextStyle(textStyle = PicoTheme.typography.bodyLarge) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(text = entry.time, modifier = Modifier.weight(1f))
            Text(text = "+${entry.step}", modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
            Text(text = "→ ${entry.total}", modifier = Modifier.weight(1f), textAlign = TextAlign.End)
        }
    }
}

@Composable
private fun SettingsPage(step: Int, onStepChange: (Int) -> Unit, onReset: () -> Unit) {
    val options = sortedSetOf(BuildConfig.COUNTER_STEP, 1, 2, 5)
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 48.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        ProvideTextStyle(textStyle = PicoTheme.typography.titleMedium) {
            Text(text = "Count step")
        }
        options.forEach { option ->
            Option(
                selected = step == option,
                onSelectChange = { if (it) onStepChange(option) },
            ) {
                Text(text = "Add $option per tap")
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = onReset, modifier = Modifier.fillMaxWidth().height(56.dp)) {
            Text(text = "Reset count")
        }
    }
}
