package com.mova.wallet.ui.wallet.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mova.wallet.domain.model.Child
import com.mova.wallet.ui.theme.AppBlue
import com.mova.wallet.ui.theme.AppGreen
import com.mova.wallet.ui.theme.AppYellow
import com.mova.wallet.ui.theme.BlueContainer
import com.mova.wallet.ui.theme.GreenContainer
import com.mova.wallet.ui.theme.OnYellow
import com.mova.wallet.ui.theme.YellowContainer
import com.mova.wallet.util.MoneyFormatter

private data class BannerStyle(
    val banner: Color,
    val onBanner: Color,
    val avatarBg: Color
)

private val childStyles = listOf(
    BannerStyle(GreenContainer, AppGreen, AppGreen),
    BannerStyle(YellowContainer, OnYellow, AppYellow),
    BannerStyle(BlueContainer, AppBlue, AppBlue)
)

@Composable
fun ChildrenSection(
    children: List<Child>,
    sectionModifier: Modifier = Modifier
) {
    Column(sectionModifier.fillMaxWidth()) {
        Text(
            text = "Linked children",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        Spacer(Modifier.height(12.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(children, key = { _, child -> child.id }) { index, child ->
                ChildCard(child, childStyles[index % childStyles.size])
            }
        }
    }
}

@Composable
private fun ChildCard(child: Child, style: BannerStyle) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = style.banner,
        shadowElevation = 0.dp,
        modifier = Modifier.width(132.dp)
    ) {
        Column(
            Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(style.avatarBg.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = child.initials,
                    style = MaterialTheme.typography.titleMedium,
                    color = style.onBanner
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = child.firstName,
                style = MaterialTheme.typography.titleSmall,
                color = style.onBanner,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = MoneyFormatter.format(child.walletBalance),
                style = MaterialTheme.typography.bodySmall,
                color = style.onBanner.copy(alpha = 0.85f),
                maxLines = 1
            )
        }
    }
}
