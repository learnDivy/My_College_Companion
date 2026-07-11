package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ElegantDarkPrimary
import com.example.ui.theme.ElegantDarkBorder
import com.example.ui.theme.ElegantDarkTextPrimary
import com.example.ui.theme.ElegantDarkSurface

/**
 * A highly polished horizontal divider displaying a clean checkered chessboard pattern.
 * This anchors sections with a strong, distinctive Chess visual signature.
 */
@Composable
fun ChessCheckeredDivider(
    modifier: Modifier = Modifier,
    thickness: androidx.compose.ui.unit.Dp = 6.dp,
    squareCount: Int = 18
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(thickness)
            .clip(RoundedCornerShape(thickness / 2))
    ) {
        for (i in 0 until squareCount) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(
                        if (i % 2 == 0) ElegantDarkPrimary 
                        else ElegantDarkBorder.copy(alpha = 0.5f)
                    )
            )
        }
    }
}

/**
 * An elegant header displaying a chess piece character (e.g. ♜, ♞, ♝, ♛, ♚, ♟)
 * paired with section text.
 */
@Composable
fun ChessSectionHeader(
    piece: String,
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Classy Chess Piece Display Circle
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(ElegantDarkSurface)
                .background(ElegantDarkPrimary.copy(alpha = 0.08f))
        ) {
            Text(
                text = piece,
                fontSize = 20.sp,
                color = ElegantDarkPrimary
            )
        }

        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = ElegantDarkTextPrimary
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        }
    }
}
