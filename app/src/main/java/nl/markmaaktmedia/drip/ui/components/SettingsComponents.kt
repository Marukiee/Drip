package nl.markmaaktmedia.drip.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.dp
import nl.markmaaktmedia.drip.ui.theme.DripIcons
import nl.markmaaktmedia.drip.ui.theme.DripMotion

/** A round tonal badge holding an icon, used at the start of every settings row. */
@Composable
fun RowIcon(icon: Painter, modifier: Modifier = Modifier, tint: Color = MaterialTheme.colorScheme.onSecondaryContainer, container: Color = MaterialTheme.colorScheme.secondaryContainer) {
    Box(modifier.size(40.dp).clip(CircleShape).background(container), contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
    }
}

@Composable
internal fun RowText(title: String, subtitle: String?, modifier: Modifier = Modifier, danger: Boolean = false) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall, color = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface)
        if (subtitle != null) {
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** A row with a switch. The whole row is the target, so the thumb is not a tiny bullseye. */
@Composable
fun SwitchRow(
    index: Int,
    total: Int,
    icon: Painter,
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
    enabled: Boolean = true,
    /**
     * Why the switch cannot be used yet, when the permission it needs is missing. The row goes grey, says it instead of its
     * description, and a tap on it calls [onBlocked] (which takes the person to where it can be allowed).
     */
    blocked: String? = null,
    onBlocked: (() -> Unit)? = null,
) {
    val usable = enabled && blocked == null
    GroupedRow(index, total, onClick = if (blocked != null) onBlocked else if (enabled) ({ onChange(!checked) }) else null) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp).then(if (blocked != null) Modifier.alpha(0.6f) else Modifier),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            RowIcon(icon)
            RowText(title, blocked ?: subtitle, Modifier.weight(1f))
            Switch(
                checked = checked && blocked == null,
                onCheckedChange = null,
                enabled = usable,
                colors = SwitchDefaults.colors(),
            )
        }
    }
}

/** A row that does something when tapped, with a chevron or a custom trailing item. */
@Composable
fun ActionRow(
    index: Int,
    total: Int,
    icon: Painter,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit,
    danger: Boolean = false,
    trailing: @Composable (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    /** For a row whose state shows in its icon (something is being shared): the colours of the icon and of its disc. */
    iconTint: Color? = null,
    iconContainer: Color? = null,
    /** Something that belongs to the row and sits under it in the same slab, such as the update bar under checking for updates. */
    below: @Composable (() -> Unit)? = null,
) {
    GroupedRow(index, total, modifier = modifier, onClick = onClick) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            val tint by androidx.compose.animation.animateColorAsState(
                iconTint ?: if (danger) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSecondaryContainer,
                nl.markmaaktmedia.drip.ui.theme.DripMotion.colourSpec(), label = "rowIconTint",
            )
            val container by androidx.compose.animation.animateColorAsState(
                iconContainer ?: if (danger) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondaryContainer,
                nl.markmaaktmedia.drip.ui.theme.DripMotion.colourSpec(), label = "rowIconContainer",
            )
            RowIcon(icon, tint = tint, container = container)
            RowText(title, subtitle, Modifier.weight(1f), danger)
            if (trailing != null) trailing() else Icon(DripIcons.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
        }
        below?.invoke()
    }
}

/**
 * A row that picks one of a few things from a menu that drops down under it: the choice is shown on the right, whole, so it can
 * be read however long it is. For choices whose names do not fit side by side in pills.
 */
@Composable
fun <T> DropdownRow(
    index: Int,
    total: Int,
    icon: Painter,
    title: String,
    subtitle: String?,
    value: String,
    options: List<Pair<T, String>>,
    onSelect: (T) -> Unit,
    /** For a value that is inherited rather than chosen here: shown in the quiet colour. */
    valueMuted: Boolean = false,
) {
    val open = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    Box {
        GroupedRow(index, total, onClick = { open.value = true }) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                RowIcon(icon)
                // One line each, so every row of the list stays the same height: the title keeps its width and a long
                // choice is cut off at its end rather than wrapped.
                if (subtitle == null) {
                    Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
                } else {
                    RowText(title, subtitle)
                }
                Text(
                    value, style = MaterialTheme.typography.labelLarge,
                    color = if (valueMuted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary,
                    maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    textAlign = androidx.compose.ui.text.style.TextAlign.End, modifier = Modifier.weight(1f),
                )
                Icon(DripIcons.ChevronDown, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
            }
        }
        // The menu hangs from a point at the right end of the bottom of the row, so it opens under the value that was tapped.
        Box(Modifier.align(Alignment.BottomEnd).padding(end = 16.dp)) {
            androidx.compose.material3.DropdownMenu(expanded = open.value, onDismissRequest = { open.value = false }) {
                options.forEach { (option, label) ->
                    androidx.compose.material3.DropdownMenuItem(text = { Text(label) }, onClick = { onSelect(option); open.value = false })
                }
            }
        }
    }
}

/** A row that explains something: a short title in bold and the words under it in the quiet colour, like the other rows. */
@Composable
fun NoteRow(index: Int, total: Int, icon: Painter, title: String, body: String) {
    GroupedRow(index, total) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            RowIcon(icon)
            RowText(title, body, Modifier.weight(1f))
        }
    }
}

/** A row that shows a value and does nothing. */
@Composable
fun InfoRow(index: Int, total: Int, icon: Painter, title: String, value: String) {
    GroupedRow(index, total) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            RowIcon(icon)
            Text(title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
            Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** A row holding arbitrary content, like a segmented control under a title. */
@Composable
fun ContentRow(index: Int, total: Int, icon: Painter, title: String, content: @Composable () -> Unit) {
    GroupedRow(index, total) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                RowIcon(icon)
                Text(title, style = MaterialTheme.typography.titleSmall)
            }
            content()
        }
    }
}

/** The dot next to a permission: green when granted, dim when not. */
@Composable
fun StatusDot(on: Boolean, modifier: Modifier = Modifier) {
    val color by animateColorAsState(
        if (on) nl.markmaaktmedia.drip.ui.theme.LocalDripExtraColors.current.online else MaterialTheme.colorScheme.outline,
        DripMotion.colourSpec(), label = "statusDot",
    )
    Box(modifier.size(10.dp).background(color, CircleShape))
}
