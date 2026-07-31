package com.mova.wallet.ui.wallet.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mova.wallet.R
import com.mova.wallet.domain.model.Child
import com.mova.wallet.ui.theme.ChildCardColor
import com.mova.wallet.util.MoneyFormatter

@Composable
fun ChildrenSection(
    children: List<Child>,
    colorByChildId: Map<String, ChildCardColor>,
    onColorSelected: (childId: String, color: ChildCardColor) -> Unit,
    sectionModifier: Modifier = Modifier
) {
    Column(sectionModifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.linked_children),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        Spacer(Modifier.height(12.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(children, key = { _, child -> child.id }) { index, child ->
                val color = colorByChildId[child.id] ?: ChildCardColor.defaultForIndex(index)
                ChildCard(
                    child = child,
                    color = color,
                    onColorSelected = { onColorSelected(child.id, it) }
                )
            }
        }
    }
}

@Composable
private fun ChildCard(
    child: Child,
    color: ChildCardColor,
    onColorSelected: (ChildCardColor) -> Unit
) {
    var showPicker by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = color.banner,
        shadowElevation = 0.dp,
        modifier = Modifier.width(140.dp)
    ) {
        Box {
            Column(
                Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(color.onBanner.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = child.initials,
                        style = MaterialTheme.typography.titleLarge,
                        color = color.onBanner
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = child.firstName,
                    style = MaterialTheme.typography.titleMedium,
                    color = color.onBanner,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = MoneyFormatter.format(child.walletBalance),
                    style = MaterialTheme.typography.titleSmall,
                    color = color.onBanner.copy(alpha = 0.85f),
                    maxLines = 1
                )
            }

            IconButton(
                onClick = { showPicker = true },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(32.dp)
            ) {
                Icon(
                    Icons.Outlined.Edit,
                    contentDescription = stringResource(R.string.change_color),
                    tint = color.onBanner,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }

    if (showPicker) {
        ColorPickerDialog(
            current = color,
            onDismiss = { showPicker = false },
            onPick = {
                onColorSelected(it)
                showPicker = false
            }
        )
    }
}

@Composable
private fun ColorPickerDialog(
    current: ChildCardColor,
    onDismiss: () -> Unit,
    onPick: (ChildCardColor) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.card_color_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ChildCardColor.entries.forEach { option ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onPick(option) }
                            .padding(vertical = 6.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(option.banner)
                                .then(
                                    if (option == current) {
                                        Modifier.border(2.dp, option.onBanner, CircleShape)
                                    } else {
                                        Modifier
                                    }
                                )
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = stringResource(option.labelRes),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.close))
            }
        }
    )
}
