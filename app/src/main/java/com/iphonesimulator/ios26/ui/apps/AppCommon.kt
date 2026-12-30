package com.iphonesimulator.ios26.ui.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBackIos
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iphonesimulator.ios26.ui.theme.IosColors

@Composable
fun IosAppHeader(
    title: String,
    isDark: Boolean,
    backLabel: String? = null,
    onBack: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(IosColors.bgPrimary(isDark))
            .padding(top = 52.dp, start = 16.dp, end = 16.dp, bottom = 10.dp)
    ) {
        if (onBack != null || trailing != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onBack != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onBack)
                            .padding(vertical = 4.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBackIos,
                            null,
                            tint = IosColors.Blue,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(backLabel ?: "Back", color = IosColors.Blue, fontSize = 16.sp)
                    }
                } else {
                    Spacer(Modifier.width(1.dp))
                }
                if (trailing != null) {
                    trailing()
                }
            }
        }
        Text(
            text = title,
            color = IosColors.textPrimary(isDark),
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun IosGroupedCard(
    isDark: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(IosColors.bgSecondary(isDark)),
        content = content
    )
}

@Composable
fun IosDivider(isDark: Boolean) {
    HorizontalDivider(
        modifier = Modifier.padding(start = 16.dp),
        thickness = 0.6.dp,
        color = IosColors.separator(isDark)
    )
}
