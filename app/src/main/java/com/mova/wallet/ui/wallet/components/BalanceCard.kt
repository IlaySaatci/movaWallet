package com.mova.wallet.ui.wallet.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mova.wallet.R
import com.mova.wallet.domain.model.Wallet
import com.mova.wallet.ui.theme.AppGreen
import com.mova.wallet.ui.theme.OnGreen
import com.mova.wallet.util.MoneyFormatter

@Composable
fun BalanceCard(
    wallet: Wallet,
    onTopUpClick: () -> Unit,
    cardModifier: Modifier = Modifier
) {
    Surface(
        modifier = cardModifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = AppGreen
    ) {
        Column(
            Modifier.padding(start = 16.dp, end = 22.dp, top = 22.dp, bottom = 10.dp)
        ) {
            Text(
                text = stringResource(R.string.available_balance),
                style = MaterialTheme.typography.labelLarge,
                color = OnGreen.copy(alpha = 0.9f)
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = MoneyFormatter.format(wallet.balance),
                style = MaterialTheme.typography.displaySmall,
                color = OnGreen
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = wallet.currency,
                style = MaterialTheme.typography.bodySmall,
                color = OnGreen.copy(alpha = 0.85f)
            )
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onTopUpClick,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = AppGreen
                    )
                ) {
                    Text(stringResource(R.string.top_up))
                }
            }
        }
    }
}
